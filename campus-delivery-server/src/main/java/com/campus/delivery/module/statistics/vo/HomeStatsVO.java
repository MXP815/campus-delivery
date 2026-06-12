package com.campus.delivery.module.statistics.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class HomeStatsVO {

    private Integer orderCount;
    
    private BigDecimal balance;
    
    private Integer creditScore;
    
    private Integer cartCount;
    
    private Integer todayOrders;
    
    private BigDecimal todayIncome;
    
    private BigDecimal rating;
    
    private Integer reviewCount;
    
    private Integer dishCount;
    
    private Integer pendingOrders;
    
    private Integer todayDeliveryCount;
    
    private Integer serviceScore;
}