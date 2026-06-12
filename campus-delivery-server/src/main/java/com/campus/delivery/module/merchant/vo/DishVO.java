package com.campus.delivery.module.merchant.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DishVO {

    private Long id;
    private Long merchantId;
    private String name;
    private String description;
    private BigDecimal price;
    private String image;
    private Integer stock;
    private Integer status;
    private String category;
    private Integer sales;
    private Boolean isHot;
    private Boolean isNew;
    private Boolean isRecommend;
    private LocalDateTime createdAt;
}
