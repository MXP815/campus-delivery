package com.campus.delivery.module.order.controller;

import com.campus.delivery.common.R;
import com.campus.delivery.module.order.service.OrderService;
import com.campus.delivery.module.order.vo.OrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "订单接单管理")
@RestController
@RequestMapping("/api/order")
public class OrderAcceptController {

    private final OrderService orderService;

    public OrderAcceptController(OrderService orderService) {
        this.orderService = orderService;
    }

    @ApiOperation("获取待接单列表")
    @GetMapping("/accept/list")
    public R<List<OrderVO>> getAcceptOrderList() {
        return R.success(orderService.getAcceptOrderList());
    }

    @ApiOperation("骑手接单")
    @PostMapping("/accept/{id}")
    public R<Void> acceptOrder(
            @ApiParam("订单 ID") @PathVariable Long id,
            @RequestParam Long riderId) {
        orderService.riderAcceptOrder(id, riderId);
        return R.success();
    }
}