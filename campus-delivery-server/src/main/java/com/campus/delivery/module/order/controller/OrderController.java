package com.campus.delivery.module.order.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.delivery.common.Constants;
import com.campus.delivery.common.R;
import com.campus.delivery.module.order.dto.CreateOrderDTO;
import com.campus.delivery.module.order.service.OrderService;
import com.campus.delivery.module.order.vo.OrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@Api(tags = "订单管理")
@RestController
@RequestMapping("/api/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @ApiOperation("创建订单")
    @PostMapping
    public R<OrderVO> createOrder(@RequestBody @Validated CreateOrderDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return R.success(orderService.createOrder(dto, userId));
    }

    @ApiOperation("支付订单")
    @PostMapping("/{id}/pay")
    public R<Void> payOrder(@PathVariable Long id,
                            @RequestParam Integer payType,
                            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        orderService.payOrder(id, userId, payType);
        return R.success();
    }

    @ApiOperation("商家接单")
    @PostMapping("/{id}/accept")
    public R<Void> acceptOrder(@PathVariable Long id, HttpServletRequest request) {
        Long merchantId = (Long) request.getAttribute("userId");
        orderService.acceptOrder(id, merchantId);
        return R.success();
    }

    @ApiOperation("取消订单")
    @PostMapping("/{id}/cancel")
    public R<Void> cancelOrder(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        orderService.cancelOrder(id, userId);
        return R.success();
    }

    @ApiOperation("骑手取餐")
    @PostMapping("/{id}/pickup")
    public R<Void> pickupOrder(@PathVariable Long id, HttpServletRequest request) {
        Long riderId = (Long) request.getAttribute("userId");
        orderService.pickupOrder(id, riderId);
        return R.success();
    }

    @ApiOperation("骑手配送")
    @PostMapping("/{id}/deliver")
    public R<Void> deliverOrder(@PathVariable Long id, HttpServletRequest request) {
        Long riderId = (Long) request.getAttribute("userId");
        orderService.deliverOrder(id, riderId);
        return R.success();
    }

    @ApiOperation("完成订单")
    @PostMapping("/{id}/complete")
    public R<Void> completeOrder(@PathVariable Long id, HttpServletRequest request) {
        Long riderId = (Long) request.getAttribute("userId");
        orderService.completeOrder(id, riderId);
        return R.success();
    }

    @ApiOperation("分页查询订单")
    @GetMapping("/page")
    public R<Page<OrderVO>> pageQuery(@RequestParam(required = false) Integer status,
                                       @RequestParam(defaultValue = "1") int pageNum,
                                       @RequestParam(defaultValue = "10") int pageSize,
                                       HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Integer userType = (Integer) request.getAttribute("userType");
        return R.success(orderService.pageQuery(userId, userType, status, pageNum, pageSize));
    }

    @ApiOperation("获取订单详情")
    @GetMapping("/{id}")
    public R<OrderVO> getOrderById(@PathVariable Long id) {
        return R.success(orderService.getOrderById(id));
    }

    @ApiOperation("根据订单号查询")
    @GetMapping("/no/{orderNo}")
    public R<OrderVO> getOrderByOrderNo(@PathVariable String orderNo) {
        return R.success(orderService.getOrderByOrderNo(orderNo));
    }
}
