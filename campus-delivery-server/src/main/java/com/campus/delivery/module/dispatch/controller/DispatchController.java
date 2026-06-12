package com.campus.delivery.module.dispatch.controller;

import com.campus.delivery.common.R;
import com.campus.delivery.module.dispatch.service.DispatchService;
import com.campus.delivery.module.user.entity.Rider;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Api(tags = "配送调度")
@RestController
@RequestMapping("/api/dispatch")
public class DispatchController {

    private final DispatchService dispatchService;

    public DispatchController(DispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    @ApiOperation("更新骑手位置")
    @PostMapping("/location")
    public R<Void> updateLocation(@RequestParam Double latitude,
                                  @RequestParam Double longitude,
                                  @RequestParam String address,
                                  HttpServletRequest request) {
        Long riderId = (Long) request.getAttribute("userId");
        dispatchService.updateRiderLocation(riderId, latitude, longitude, address);
        return R.success();
    }

    @ApiOperation("获取可用骑手")
    @GetMapping("/riders")
    public R<List<Rider>> getAvailableRiders() {
        return R.success(dispatchService.getAvailableRiders());
    }

    @ApiOperation("手动派单")
    @PostMapping("/assign/{orderId}")
    public R<Void> assignRider(@PathVariable Long orderId, @RequestParam Long riderId) {
        dispatchService.autoDispatch(orderId);
        return R.success();
    }
}
