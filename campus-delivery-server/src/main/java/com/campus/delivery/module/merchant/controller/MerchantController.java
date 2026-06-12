package com.campus.delivery.module.merchant.controller;

import com.campus.delivery.common.R;
import com.campus.delivery.module.user.entity.Merchant;
import com.campus.delivery.module.merchant.service.MerchantService;
import com.campus.delivery.module.merchant.vo.MerchantListVO;
import com.campus.delivery.module.merchant.vo.DishVO;
import com.campus.delivery.module.merchant.service.DishService;
import com.campus.delivery.module.order.vo.OrderVO;
import com.campus.delivery.module.order.service.OrderService;
import com.campus.delivery.module.statistics.vo.StatisticsVO;
import com.campus.delivery.module.statistics.service.StatisticsService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Api(tags = "商家管理")
@RestController
@RequestMapping("/api/merchant")
public class MerchantController {

    private final MerchantService merchantService;
    private final DishService dishService;
    private final OrderService orderService;
    private final StatisticsService statisticsService;

    public MerchantController(MerchantService merchantService, DishService dishService, 
                             OrderService orderService, StatisticsService statisticsService) {
        this.merchantService = merchantService;
        this.dishService = dishService;
        this.orderService = orderService;
        this.statisticsService = statisticsService;
    }

    @ApiOperation("获取商家列表")
    @GetMapping("/list")
    public R<List<MerchantListVO>> getMerchantList() {
        return R.success(merchantService.getMerchantList());
    }

    @ApiOperation("获取热门商家列表")
    @GetMapping("/hot")
    public R<List<MerchantListVO>> getHotMerchantList(@RequestParam(defaultValue = "4") Integer limit) {
        return R.success(merchantService.getHotMerchantList(limit));
    }

    @ApiOperation("获取当前商家信息")
    @GetMapping("/info")
    public R<Merchant> getMerchantInfo() {
        return R.success(merchantService.getMerchantInfo());
    }

    @ApiOperation("更新商家信息")
    @PutMapping("/info")
    public R<Merchant> updateMerchantInfo(@RequestBody Merchant merchant) {
        return R.success(merchantService.updateMerchantInfo(merchant));
    }

    @ApiOperation("获取店铺信息")
    @GetMapping("/shop")
    public R<Merchant> getShopInfo() {
        return R.success(merchantService.getMerchantInfo());
    }

    @ApiOperation("更新店铺信息")
    @PutMapping("/shop")
    public R<Merchant> updateShopInfo(@RequestBody Merchant merchant) {
        return R.success(merchantService.updateMerchantInfo(merchant));
    }

    @ApiOperation("获取商家订单列表")
    @GetMapping("/orders")
    public R<Page<OrderVO>> getMerchantOrders(@RequestParam(required = false) Integer status,
                                               @RequestParam(defaultValue = "1") int pageNum,
                                               @RequestParam(defaultValue = "10") int pageSize,
                                               HttpServletRequest request) {
        Long merchantId = (Long) request.getAttribute("userId");
        return R.success(orderService.getOrdersByMerchant(merchantId, status, pageNum, pageSize));
    }

    @ApiOperation("商家接单")
    @PostMapping("/orders/{orderId}/accept")
    public R<Void> acceptOrder(@PathVariable Long orderId, HttpServletRequest request) {
        Long merchantId = (Long) request.getAttribute("userId");
        orderService.acceptOrder(orderId, merchantId);
        return R.success();
    }

    @ApiOperation("商家拒绝订单")
    @PostMapping("/orders/{orderId}/reject")
    public R<Void> rejectOrder(@PathVariable Long orderId, HttpServletRequest request) {
        Long merchantId = (Long) request.getAttribute("userId");
        orderService.rejectOrder(orderId, merchantId);
        return R.success();
    }

    @ApiOperation("商家开始配送")
    @PostMapping("/orders/{orderId}/start-delivery")
    public R<Void> startDelivery(@PathVariable Long orderId, HttpServletRequest request) {
        Long merchantId = (Long) request.getAttribute("userId");
        orderService.startDelivery(orderId, merchantId);
        return R.success();
    }

    @ApiOperation("商家完成订单")
    @PostMapping("/orders/{orderId}/complete")
    public R<Void> completeOrder(@PathVariable Long orderId, HttpServletRequest request) {
        Long merchantId = (Long) request.getAttribute("userId");
        orderService.merchantCompleteOrder(orderId, merchantId);
        return R.success();
    }

    @ApiOperation("获取商家菜品列表")
    @GetMapping("/dishes")
    public R<List<DishVO>> getMerchantDishes(HttpServletRequest request) {
        Long merchantId = (Long) request.getAttribute("userId");
        return R.success(dishService.getDishesByMerchant(merchantId));
    }

    @ApiOperation("获取商家统计数据")
    @GetMapping("/statistics")
    public R<StatisticsVO> getMerchantStatistics(HttpServletRequest request) {
        Long merchantId = (Long) request.getAttribute("userId");
        return R.success(statisticsService.getMerchantStatistics(merchantId));
    }
}