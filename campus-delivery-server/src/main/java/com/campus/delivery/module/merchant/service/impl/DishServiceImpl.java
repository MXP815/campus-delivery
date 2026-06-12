package com.campus.delivery.module.merchant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.delivery.common.BusinessException;
import com.campus.delivery.module.merchant.dto.DishDTO;
import com.campus.delivery.module.merchant.entity.Dish;
import com.campus.delivery.module.merchant.mapper.DishMapper;
import com.campus.delivery.module.merchant.service.DishService;
import com.campus.delivery.module.merchant.vo.DishVO;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class DishServiceImpl extends ServiceImpl<DishMapper, Dish> implements DishService {

    private static final String DISH_CACHE_KEY = "dish:";

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public void addDish(DishDTO dto, Long merchantId) {
        Dish dish = new Dish();
        BeanUtils.copyProperties(dto, dish);
        dish.setMerchantId(merchantId);
        dish.setSales(0);
        dish.setCreatedAt(LocalDateTime.now());
        this.save(dish);
    }

    @Override
    public void updateDish(DishDTO dto, Long merchantId) {
        Dish dish = this.getById(dto.getId());
        if (dish == null) {
            throw new BusinessException("菜品不存在");
        }
        if (!dish.getMerchantId().equals(merchantId)) {
            throw new BusinessException("无权操作");
        }
        BeanUtils.copyProperties(dto, dish);
        this.updateById(dish);
        redisTemplate.delete(DISH_CACHE_KEY + dto.getId());
    }

    @Override
    public void deleteDish(Long id, Long merchantId) {
        Dish dish = this.getById(id);
        if (dish == null) {
            throw new BusinessException("菜品不存在");
        }
        if (!dish.getMerchantId().equals(merchantId)) {
            throw new BusinessException("无权操作");
        }
        this.removeById(id);
        redisTemplate.delete(DISH_CACHE_KEY + id);
    }

    @Override
    public Page<DishVO> pageQuery(DishDTO dto, int pageNum, int pageSize) {
        Page<Dish> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Dish> wrapper = new LambdaQueryWrapper<>();
        if (dto.getMerchantId() != null) {
            wrapper.eq(Dish::getMerchantId, dto.getMerchantId());
        }
        if (dto.getStatus() != null) {
            wrapper.eq(Dish::getStatus, dto.getStatus());
        }
        if (dto.getCategory() != null) {
            wrapper.eq(Dish::getCategory, dto.getCategory());
        }
        wrapper.orderByDesc(Dish::getSales);
        Page<Dish> result = this.page(page, wrapper);
        Page<DishVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(dish -> {
            DishVO vo = new DishVO();
            BeanUtils.copyProperties(dish, vo);
            return vo;
        }).collect(Collectors.toList()));
        return voPage;
    }

    @Override
    public List<DishVO> getDishesByMerchant(Long merchantId) {
        List<Dish> dishes = this.list(new LambdaQueryWrapper<Dish>()
                .eq(Dish::getMerchantId, merchantId)
                .eq(Dish::getStatus, 1)
                .orderByDesc(Dish::getSales));
        return dishes.stream().map(dish -> {
            DishVO vo = new DishVO();
            BeanUtils.copyProperties(dish, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public DishVO getDishById(Long id) {
        DishVO vo = (DishVO) redisTemplate.opsForValue().get(DISH_CACHE_KEY + id);
        if (vo == null) {
            Dish dish = this.getById(id);
            if (dish == null) {
                return null;
            }
            vo = new DishVO();
            BeanUtils.copyProperties(dish, vo);
            redisTemplate.opsForValue().set(DISH_CACHE_KEY + id, vo, 30, TimeUnit.MINUTES);
        }
        return vo;
    }

    @Override
    @Transactional
    public void updateStock(Long dishId, Integer count) {
        Dish dish = this.getById(dishId);
        if (dish == null) {
            throw new BusinessException("菜品不存在");
        }
        if (dish.getStock() < count) {
            throw new BusinessException("库存不足");
        }
        dish.setStock(dish.getStock() - count);
        dish.setSales(dish.getSales() + count);
        this.updateById(dish);
        redisTemplate.delete(DISH_CACHE_KEY + dishId);
    }
}
