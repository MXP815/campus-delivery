package com.campus.delivery.module.statistics.service.impl;

import com.campus.delivery.common.Constants;
import com.campus.delivery.module.user.entity.Merchant;
import com.campus.delivery.module.merchant.entity.Dish;
import com.campus.delivery.module.user.mapper.MerchantMapper;
import com.campus.delivery.module.merchant.mapper.DishMapper;
import com.campus.delivery.module.order.entity.Order;
import com.campus.delivery.module.order.mapper.OrderMapper;
import com.campus.delivery.module.statistics.service.StatisticsService;
import com.campus.delivery.module.statistics.vo.HomeStatsVO;
import com.campus.delivery.module.statistics.vo.StatisticsVO;
import com.campus.delivery.module.user.entity.Student;
import com.campus.delivery.module.user.mapper.StudentMapper;
import com.campus.delivery.module.user.entity.User;
import com.campus.delivery.module.user.mapper.UserMapper;
import com.campus.delivery.module.user.entity.Rider;
import com.campus.delivery.module.user.mapper.RiderMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private UserMapper userMapper;
    
    @Resource
    private StudentMapper studentMapper;
    
    @Resource
    private MerchantMapper merchantMapper;
    
    @Resource
    private RiderMapper riderMapper;
    
    @Resource
    private DishMapper dishMapper;

    @Override
    public StatisticsVO getStatistics() {
        StatisticsVO vo = new StatisticsVO();
        
        // 今日订单数
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        Long todayOrders = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .ge(Order::getCreatedAt, todayStart)
                .le(Order::getCreatedAt, todayEnd));
        vo.setTodayOrders(todayOrders != null ? todayOrders.intValue() : 0);

        // 今日收入
        BigDecimal todayIncome = orderMapper.sumTotalAmount(todayStart, todayEnd);
        vo.setTodayIncome(todayIncome != null ? todayIncome : BigDecimal.ZERO);

        // 累计用户数
        Long totalUsers = userMapper.selectCount(null);
        vo.setTotalUsers(totalUsers != null ? totalUsers.intValue() : 0);

        // 累计订单数
        Long totalOrders = orderMapper.selectCount(null);
        vo.setTotalOrders(totalOrders != null ? totalOrders.intValue() : 0);

        return vo;
    }
    
    @Override
    public HomeStatsVO getHomeStats(Integer userType, Long userId) {
        HomeStatsVO vo = new HomeStatsVO();
        
        if (userType == null || userId == null) {
            return vo;
        }
        
        // 今日开始和结束时间
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        
        switch (userType) {
            case Constants.UserType.STUDENT:
                // 学生用户统计
                Student student = studentMapper.selectById(userId);
                if (student != null) {
                    Long orderCount = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                            .eq(Order::getUserId, userId));
                    vo.setOrderCount(orderCount != null ? orderCount.intValue() : 0);
                    vo.setBalance(student.getBalance());
                    vo.setCreditScore(student.getCreditScore());
                }
                
                // 购物车数量
                Long cartCount = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                        .eq(Order::getUserId, userId)
                        .eq(Order::getStatus, 0));
                vo.setCartCount(cartCount != null ? cartCount.intValue() : 0);
                break;
                
            case Constants.UserType.MERCHANT:
                // 商家用户统计
                Merchant merchant = merchantMapper.selectById(userId);
                if (merchant != null) {
                    // 今日订单数
                    Long todayOrderCount = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                            .eq(Order::getMerchantId, userId)
                            .ge(Order::getCreatedAt, todayStart)
                            .le(Order::getCreatedAt, todayEnd));
                    vo.setTodayOrders(todayOrderCount != null ? todayOrderCount.intValue() : 0);
                    
                    // 今日收入
                    BigDecimal todayIncome = orderMapper.sumMerchantIncome(userId, todayStart, todayEnd);
                    vo.setTodayIncome(todayIncome != null ? todayIncome : BigDecimal.ZERO);
                    
                    // 店铺评分
                    vo.setRating(merchant.getRating() != null ? merchant.getRating() : BigDecimal.ZERO);
                    vo.setReviewCount(merchant.getReviewCount() != null ? merchant.getReviewCount() : 0);
                    
                    // 在售菜品数
                    Long dishCount = dishMapper.selectCount(new LambdaQueryWrapper<Dish>()
                            .eq(Dish::getMerchantId, userId)
                            .eq(Dish::getStatus, 1));
                    vo.setDishCount(dishCount != null ? dishCount.intValue() : 0);
                }
                break;
                
            case Constants.UserType.RIDER:
                // 骑手用户统计
                Rider rider = riderMapper.selectById(userId);
                if (rider != null) {
                    vo.setTodayOrders(rider.getTodayOrders() != null ? rider.getTodayOrders() : 0);
                    vo.setTodayIncome(rider.getTodayIncome() != null ? rider.getTodayIncome() : BigDecimal.ZERO);
                    vo.setRating(rider.getRating() != null ? rider.getRating() : BigDecimal.ZERO);
                    vo.setPendingOrders(rider.getPendingOrders() != null ? rider.getPendingOrders() : 0);
                }
                break;
        }
        
        return vo;
    }
    
    @Override
    public StatisticsVO getMerchantStatistics(Long merchantId) {
        StatisticsVO vo = new StatisticsVO();
        
        // 今日订单数
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        Long todayOrders = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId)
                .ge(Order::getCreatedAt, todayStart)
                .le(Order::getCreatedAt, todayEnd));
        vo.setTodayOrders(todayOrders != null ? todayOrders.intValue() : 0);

        // 今日收入
        BigDecimal todayIncome = orderMapper.sumMerchantIncome(merchantId, todayStart, todayEnd);
        vo.setTodayIncome(todayIncome != null ? todayIncome : BigDecimal.ZERO);

        // 累计订单数
        Long totalOrders = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId));
        vo.setTotalOrders(totalOrders != null ? totalOrders.intValue() : 0);

        // 在售菜品数
        Long dishCount = dishMapper.selectCount(new LambdaQueryWrapper<Dish>()
                .eq(Dish::getMerchantId, merchantId)
                .eq(Dish::getStatus, 1));
        vo.setTotalUsers(dishCount != null ? dishCount.intValue() : 0);

        return vo;
    }
}
