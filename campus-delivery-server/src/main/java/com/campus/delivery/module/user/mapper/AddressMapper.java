package com.campus.delivery.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.delivery.module.user.entity.Address;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface AddressMapper extends BaseMapper<Address> {

    @Select("SELECT * FROM address WHERE user_id = #{userId} AND deleted = 0 ORDER BY is_default DESC")
    List<Address> selectByUserId(@Param("userId") Long userId);

    @Update("UPDATE address SET is_default = 0 WHERE user_id = #{userId}")
    void resetDefault(@Param("userId") Long userId);
}