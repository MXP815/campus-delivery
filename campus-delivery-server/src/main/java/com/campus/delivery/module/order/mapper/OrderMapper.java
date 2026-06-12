package com.campus.delivery.module.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.delivery.module.order.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    @Select("SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE created_at >= #{startTime} AND created_at <= #{endTime}")
    BigDecimal sumTotalAmount(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    @Select("SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE merchant_id = #{merchantId} AND created_at >= #{startTime} AND created_at <= #{endTime}")
    BigDecimal sumMerchantIncome(@Param("merchantId") Long merchantId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
}
