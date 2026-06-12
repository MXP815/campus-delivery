package com.campus.delivery.module.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.delivery.common.BusinessException;
import com.campus.delivery.common.Constants;
import com.campus.delivery.config.RabbitMQConfig;
import com.campus.delivery.module.merchant.entity.Dish;
import com.campus.delivery.module.merchant.mapper.DishMapper;
import com.campus.delivery.module.order.dto.CreateOrderDTO;
import com.campus.delivery.module.order.entity.Order;
import com.campus.delivery.module.order.entity.OrderItem;
import com.campus.delivery.module.order.mapper.OrderMapper;
import com.campus.delivery.module.order.mapper.OrderItemMapper;
import com.campus.delivery.module.order.service.OrderService;
import com.campus.delivery.module.order.vo.OrderItemVO;
import com.campus.delivery.module.order.vo.OrderVO;
import com.campus.delivery.module.user.entity.Merchant;
import com.campus.delivery.module.user.entity.Student;
import com.campus.delivery.module.user.mapper.MerchantMapper;
import com.campus.delivery.module.user.mapper.StudentMapper;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Resource
    private OrderItemMapper orderItemMapper;

    @Resource
    private DishMapper dishMapper;

    @Resource
    private StudentMapper studentMapper;

    @Resource
    private MerchantMapper merchantMapper;

    @Autowired(required = false)
    private RedissonClient redissonClient;

    @Resource
    private RabbitTemplate rabbitTemplate;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    @Transactional
    public OrderVO createOrder(CreateOrderDTO dto, Long userId) {
        Student student = studentMapper.selectById(userId);
        if (student == null) {
            throw new BusinessException("用户不存在");
        }
        if (dto.getDeliveryAddress() == null || dto.getDeliveryAddress().isEmpty()) {
            dto.setDeliveryAddress(student.getDefaultAddress());
        }
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setMerchantId(dto.getMerchantId());
        order.setStatus(Constants.OrderStatus.PENDING_PAYMENT);
        order.setDeliveryAddress(dto.getDeliveryAddress());
        order.setGeoHash(dto.getGeoHash());
        order.setRemark(dto.getRemark());
        order.setPayType(dto.getPayType());
        BigDecimal deliveryFee = dto.getDeliveryFee();
        if (deliveryFee == null) {
            deliveryFee = new BigDecimal("2.00");
        }
        order.setDeliveryFee(deliveryFee);
        order.setDiscountAmount(BigDecimal.ZERO);
        this.save(order);
        
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        
        List<CreateOrderDTO.OrderItemDTO> items = dto.getItems();
        for (CreateOrderDTO.OrderItemDTO itemDTO : items) {
            Long dishId = itemDTO.getDishId();
            Integer quantity = itemDTO.getQuantity();
            
            Dish dish = dishMapper.selectById(dishId);
            if (dish == null) {
                throw new BusinessException("菜品不存在: " + dishId);
            }
            
            Integer stock = dish.getStock();
            if (stock != null && quantity != null && stock < quantity) {
                throw new BusinessException("菜品库存不足: " + dish.getName());
            }
            
            if (stock != null && quantity != null) {
                dish.setStock(stock - quantity);
                Integer sales = dish.getSales();
                if (sales == null) sales = 0;
                dish.setSales(sales + quantity);
                dishMapper.updateById(dish);
            }
            
            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setDishId(dish.getId());
            item.setDishName(dish.getName());
            item.setDishImage(dish.getImage());
            item.setPrice(dish.getPrice());
            item.setQuantity(quantity);
            BigDecimal subtotal = dish.getPrice().multiply(new BigDecimal(quantity));
            item.setSubtotal(subtotal);
            orderItems.add(item);
            totalAmount = totalAmount.add(subtotal);
        }
        
        for (OrderItem item : orderItems) {
            orderItemMapper.insert(item);
        }
        order.setTotalAmount(totalAmount.add(order.getDeliveryFee()));
        this.updateById(order);
        
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);
        vo.setItems(orderItems.stream().map(item -> {
            OrderItemVO itemVO = new OrderItemVO();
            BeanUtils.copyProperties(item, itemVO);
            return itemVO;
        }).collect(Collectors.toList()));
        return vo;
    }

    @Override
    public void payOrder(Long orderId, Long userId, Integer payType) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作");
        }
        if (order.getStatus() != Constants.OrderStatus.PENDING_PAYMENT) {
            throw new BusinessException("订单状态不正确");
        }
        order.setStatus(Constants.OrderStatus.PAID);
        order.setPayType(payType);
        order.setPayTime(LocalDateTime.now());
        this.updateById(order);
        rabbitTemplate.convertAndSend(RabbitMQConfig.NOTIFY_EXCHANGE, RabbitMQConfig.NOTIFY_ROUTING_KEY, order.getId());
    }

    @Override
    public void acceptOrder(Long orderId, Long merchantId) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getMerchantId().equals(merchantId)) {
            throw new BusinessException("无权操作");
        }
        if (order.getStatus() != Constants.OrderStatus.PAID) {
            throw new BusinessException("订单状态不正确");
        }
        order.setStatus(Constants.OrderStatus.ACCEPTED);
        order.setAcceptTime(LocalDateTime.now());
        this.updateById(order);
    }

    @Override
    public void cancelOrder(Long orderId, Long userId) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作");
        }
        if (order.getStatus() > Constants.OrderStatus.PAID) {
            throw new BusinessException("订单已无法取消");
        }
        order.setStatus(Constants.OrderStatus.CANCELLED);
        order.setCancelTime(LocalDateTime.now());
        this.updateById(order);
        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        for (OrderItem item : items) {
            Dish dish = dishMapper.selectById(item.getDishId());
            dish.setStock(dish.getStock() + item.getQuantity());
            dish.setSales(dish.getSales() - item.getQuantity());
            dishMapper.updateById(dish);
        }
    }

    @Override
    public void assignRider(Long orderId, Long riderId) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        order.setRiderId(riderId);
        this.updateById(order);
    }

    @Override
    public void pickupOrder(Long orderId, Long riderId) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getRiderId().equals(riderId)) {
            throw new BusinessException("无权操作");
        }
        if (order.getStatus() != Constants.OrderStatus.ACCEPTED) {
            throw new BusinessException("订单状态不正确");
        }
        order.setStatus(Constants.OrderStatus.DELIVERING);
        order.setDeliverTime(LocalDateTime.now());
        this.updateById(order);
    }

    @Override
    public void deliverOrder(Long orderId, Long riderId) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getRiderId().equals(riderId)) {
            throw new BusinessException("无权操作");
        }
        order.setStatus(Constants.OrderStatus.DELIVERING);
        this.updateById(order);
    }

    @Override
    public void completeOrder(Long orderId, Long riderId) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getRiderId().equals(riderId)) {
            throw new BusinessException("无权操作");
        }
        if (order.getStatus() != Constants.OrderStatus.DELIVERING) {
            throw new BusinessException("订单状态不正确");
        }
        order.setStatus(Constants.OrderStatus.COMPLETED);
        order.setCompleteTime(LocalDateTime.now());
        this.updateById(order);
    }

    @Override
    public Page<OrderVO> pageQuery(Long userId, Integer userType, Integer status, int pageNum, int pageSize) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        switch (userType) {
            case Constants.UserType.STUDENT:
                wrapper.eq(Order::getUserId, userId);
                break;
            case Constants.UserType.MERCHANT:
                wrapper.eq(Order::getMerchantId, userId);
                break;
            case Constants.UserType.RIDER:
                wrapper.eq(Order::getRiderId, userId);
                break;
        }
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreatedAt);
        Page<Order> result = this.page(page, wrapper);
        Page<OrderVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        List<OrderVO> voList = result.getRecords().stream().map(order -> {
            OrderVO vo = new OrderVO();
            BeanUtils.copyProperties(order, vo);
            List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId()));
            vo.setItems(items.stream().map(item -> {
                OrderItemVO itemVO = new OrderItemVO();
                BeanUtils.copyProperties(item, itemVO);
                return itemVO;
            }).collect(Collectors.toList()));
            if (order.getMerchantId() != null) {
                Merchant merchant = merchantMapper.selectById(order.getMerchantId());
                if (merchant != null) {
                    vo.setMerchantName(merchant.getShopName());
                }
            }
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public OrderVO getOrderById(Long orderId) {
        Order order = this.getById(orderId);
        if (order == null) {
            return null;
        }
        return buildOrderVO(order);
    }

    @Override
    public OrderVO getOrderByOrderNo(String orderNo) {
        Order order = this.getOne(new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo));
        if (order == null) {
            return null;
        }
        return buildOrderVO(order);
    }

    @Override
    public List<OrderVO> getAcceptOrderList() {
        // 获取状态为待接单（已派单给骑手但骑手未接单）的订单
        List<Order> orders = this.list(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, Constants.OrderStatus.WAITING_ACCEPT));
        
        return orders.stream().map(this::buildOrderVO).collect(Collectors.toList());
    }

    @Override
    public void riderAcceptOrder(Long orderId, Long riderId) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != Constants.OrderStatus.WAITING_ACCEPT) {
            throw new BusinessException("订单状态不正确，无法接单");
        }
        
        // 更新订单状态为配送中
        order.setStatus(Constants.OrderStatus.DELIVERING);
        order.setRiderId(riderId);
        order.setAcceptTime(LocalDateTime.now());
        this.updateById(order);
    }

    @Override
    public void rejectOrder(Long orderId, Long merchantId) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getMerchantId().equals(merchantId)) {
            throw new BusinessException("无权操作");
        }
        if (order.getStatus() != Constants.OrderStatus.PAID) {
            throw new BusinessException("订单状态不正确");
        }
        order.setStatus(Constants.OrderStatus.CANCELLED);
        order.setCancelTime(LocalDateTime.now());
        this.updateById(order);
        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        for (OrderItem item : items) {
            Dish dish = dishMapper.selectById(item.getDishId());
            dish.setStock(dish.getStock() + item.getQuantity());
            dish.setSales(dish.getSales() - item.getQuantity());
            dishMapper.updateById(dish);
        }
    }

    @Override
    public void startDelivery(Long orderId, Long merchantId) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getMerchantId().equals(merchantId)) {
            throw new BusinessException("无权操作");
        }
        if (order.getStatus() != Constants.OrderStatus.ACCEPTED) {
            throw new BusinessException("订单状态不正确");
        }
        order.setStatus(Constants.OrderStatus.WAITING_DELIVERY);
        this.updateById(order);
    }

    @Override
    public void merchantCompleteOrder(Long orderId, Long merchantId) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getMerchantId().equals(merchantId)) {
            throw new BusinessException("无权操作");
        }
        order.setStatus(Constants.OrderStatus.WAITING_DELIVERY);
        this.updateById(order);
    }

    @Override
    public Page<OrderVO> getOrdersByMerchant(Long merchantId, Integer status, int pageNum, int pageSize) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getMerchantId, merchantId);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreatedAt);
        Page<Order> result = this.page(page, wrapper);
        Page<OrderVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        List<OrderVO> voList = result.getRecords().stream().map(order -> {
            OrderVO vo = new OrderVO();
            BeanUtils.copyProperties(order, vo);
            List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId()));
            vo.setItems(items.stream().map(item -> {
                OrderItemVO itemVO = new OrderItemVO();
                BeanUtils.copyProperties(item, itemVO);
                return itemVO;
            }).collect(Collectors.toList()));
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);
        return voPage;
    }

    private OrderVO buildOrderVO(Order order) {
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);
        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId()));
        vo.setItems(items.stream().map(item -> {
            OrderItemVO itemVO = new OrderItemVO();
            BeanUtils.copyProperties(item, itemVO);
            return itemVO;
        }).collect(Collectors.toList()));
        return vo;
    }

    private String generateOrderNo() {
        return "ORD" + System.currentTimeMillis() + String.format("%04d", (int) (Math.random() * 10000));
    }
}
