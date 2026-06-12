package com.campus.delivery.module.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.delivery.module.order.dto.CreateOrderDTO;
import com.campus.delivery.module.order.entity.Order;
import com.campus.delivery.module.order.vo.OrderVO;

import java.util.List;

public interface OrderService extends IService<Order> {

    OrderVO createOrder(CreateOrderDTO dto, Long userId);

    void payOrder(Long orderId, Long userId, Integer payType);

    void acceptOrder(Long orderId, Long merchantId);

    void rejectOrder(Long orderId, Long merchantId);

    void cancelOrder(Long orderId, Long userId);

    void assignRider(Long orderId, Long riderId);

    void pickupOrder(Long orderId, Long riderId);

    void deliverOrder(Long orderId, Long riderId);

    void completeOrder(Long orderId, Long riderId);
    
    void startDelivery(Long orderId, Long merchantId);
    
    void merchantCompleteOrder(Long orderId, Long merchantId);

    Page<OrderVO> pageQuery(Long userId, Integer userType, Integer status, int pageNum, int pageSize);

    Page<OrderVO> getOrdersByMerchant(Long merchantId, Integer status, int pageNum, int pageSize);

    OrderVO getOrderById(Long orderId);

    OrderVO getOrderByOrderNo(String orderNo);
    
    List<OrderVO> getAcceptOrderList();
    
    void riderAcceptOrder(Long orderId, Long riderId);
}
