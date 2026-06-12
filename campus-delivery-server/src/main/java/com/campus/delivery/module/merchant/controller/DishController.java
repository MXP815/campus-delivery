package com.campus.delivery.module.merchant.controller;

import com.campus.delivery.common.Constants;
import com.campus.delivery.common.R;
import com.campus.delivery.module.merchant.dto.DishDTO;
import com.campus.delivery.module.merchant.service.DishService;
import com.campus.delivery.module.merchant.vo.DishVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

@Api(tags = "菜品管理")
@RestController
@RequestMapping("/api/dish")
public class DishController {

    private final DishService dishService;

    public DishController(DishService dishService) {
        this.dishService = dishService;
    }

    @ApiOperation("添加菜品")
    @PostMapping
    public R<Void> addDish(@RequestBody @Valid DishDTO dto, HttpServletRequest request) {
        Long merchantId = (Long) request.getAttribute("userId");
        dishService.addDish(dto, merchantId);
        return R.success();
    }

    @ApiOperation("更新菜品")
    @PutMapping
    public R<Void> updateDish(@RequestBody @Valid DishDTO dto, HttpServletRequest request) {
        Long merchantId = (Long) request.getAttribute("userId");
        dishService.updateDish(dto, merchantId);
        return R.success();
    }

    @ApiOperation("删除菜品")
    @DeleteMapping("/{id}")
    public R<Void> deleteDish(@PathVariable Long id, HttpServletRequest request) {
        Long merchantId = (Long) request.getAttribute("userId");
        dishService.deleteDish(id, merchantId);
        return R.success();
    }

    @ApiOperation("分页查询菜品")
    @GetMapping("/page")
    public R<Page<DishVO>> pageQuery(DishDTO dto,
                                      @RequestParam(defaultValue = "1") int pageNum,
                                      @RequestParam(defaultValue = "10") int pageSize) {
        return R.success(dishService.pageQuery(dto, pageNum, pageSize));
    }

    @ApiOperation("获取商家菜品列表")
    @GetMapping("/merchant/{merchantId}")
    public R<List<DishVO>> getDishesByMerchant(@PathVariable Long merchantId) {
        return R.success(dishService.getDishesByMerchant(merchantId));
    }

    @ApiOperation("获取当前商家菜品列表")
    @GetMapping("/merchant")
    public R<List<DishVO>> getCurrentMerchantDishes(HttpServletRequest request) {
        Long merchantId = (Long) request.getAttribute("userId");
        return R.success(dishService.getDishesByMerchant(merchantId));
    }

    @ApiOperation("获取菜品详情")
    @GetMapping("/{id}")
    public R<DishVO> getDishById(@PathVariable Long id) {
        return R.success(dishService.getDishById(id));
    }

    @ApiOperation("前端菜品列表(上架)")
    @GetMapping("/list")
    public R<List<DishVO>> getOnSaleDishes() {
        DishDTO dto = new DishDTO();
        dto.setStatus(Constants.DishStatus.ON_SALE);
        return R.success(dishService.pageQuery(dto, 1, 100).getRecords());
    }
}
