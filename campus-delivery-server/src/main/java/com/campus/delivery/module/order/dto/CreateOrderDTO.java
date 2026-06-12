package com.campus.delivery.module.order.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateOrderDTO {

    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    @NotEmpty(message = "菜品列表不能为空")
    private List<OrderItemDTO> items;

    private String deliveryAddress;

    private String geoHash;

    private String remark;

    private Integer payType;

    private BigDecimal deliveryFee;

    @Data
    public static class OrderItemDTO {
        @NotNull(message = "菜品ID不能为空")
        private Long dishId;
        
        @NotNull(message = "数量不能为空")
        private Integer quantity;
    }
}
