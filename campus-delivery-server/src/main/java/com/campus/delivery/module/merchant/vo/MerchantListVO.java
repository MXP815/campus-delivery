package com.campus.delivery.module.merchant.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class MerchantListVO {

    private Long id;
    
    private String merchantName;
    
    private String shopName;
    
    private String address;
    
    private String category;
    
    private String description;
    
    private String avatar;
    
    private BigDecimal rating;
    
    private Integer reviewCount;
    
    private Integer deliveryTime;
}