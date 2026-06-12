package com.campus.delivery.module.cart.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.delivery.module.cart.entity.Cart;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Delete;

import java.util.List;

@Mapper
public interface CartMapper extends BaseMapper<Cart> {

    @Select("SELECT * FROM cart WHERE user_id = #{userId} AND deleted = 0")
    List<Cart> selectByUserId(@Param("userId") Long userId);
    
    @Select("SELECT * FROM cart WHERE user_id = #{userId} AND dish_id = #{dishId} AND deleted = 0")
    Cart selectByUserIdAndDishId(@Param("userId") Long userId, @Param("dishId") Long dishId);
    
    @Delete("UPDATE cart SET deleted = 1 WHERE user_id = #{userId}")
    void deleteByUserId(@Param("userId") Long userId);
}
