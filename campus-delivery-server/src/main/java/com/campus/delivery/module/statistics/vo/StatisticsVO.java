package com.campus.delivery.module.statistics.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class StatisticsVO {

    private Integer todayOrders;
    
    private BigDecimal todayIncome;
    
    private Integer totalUsers;
    
    private Integer totalOrders;
}
