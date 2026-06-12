package com.campus.delivery.module.merchant.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.delivery.module.merchant.dto.DishDTO;
import com.campus.delivery.module.merchant.entity.Dish;
import com.campus.delivery.module.merchant.vo.DishVO;

import java.util.List;

public interface DishService extends IService<Dish> {

    void addDish(DishDTO dto, Long merchantId);

    void updateDish(DishDTO dto, Long merchantId);

    void deleteDish(Long id, Long merchantId);

    Page<DishVO> pageQuery(DishDTO dto, int pageNum, int pageSize);

    List<DishVO> getDishesByMerchant(Long merchantId);

    DishVO getDishById(Long id);

    void updateStock(Long dishId, Integer count);
}
