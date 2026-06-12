package com.campus.delivery.module.user.controller;

import com.campus.delivery.common.R;
import com.campus.delivery.module.user.entity.Address;
import com.campus.delivery.module.user.service.AddressService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Api(tags = "地址管理")
@RestController
@RequestMapping("/api/address")
public class AddressController {

    @Resource
    private AddressService addressService;

    private Long getUserId() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return null;
        }
        HttpServletRequest request = attributes.getRequest();
        return (Long) request.getAttribute("userId");
    }

    @ApiOperation("获取地址列表")
    @GetMapping
    public R<List<Address>> getAddressList() {
        Long userId = getUserId();
        return R.success(addressService.getAddressesByUserId(userId));
    }

    @ApiOperation("添加地址")
    @PostMapping
    public R<Address> addAddress(@RequestBody Address address) {
        Long userId = getUserId();
        Address result = addressService.addAddress(userId, address);
        return R.success(result);
    }

    @ApiOperation("更新地址")
    @PutMapping("/{id}")
    public R<Address> updateAddress(@PathVariable Long id, @RequestBody Address address) {
        Long userId = getUserId();
        Address result = addressService.updateAddress(userId, id, address);
        return R.success(result);
    }

    @ApiOperation("删除地址")
    @DeleteMapping("/{id}")
    public R<Void> deleteAddress(@PathVariable Long id) {
        Long userId = getUserId();
        addressService.deleteAddress(userId, id);
        return R.success();
    }

    @ApiOperation("设置默认地址")
    @PostMapping("/{id}/default")
    public R<Void> setDefaultAddress(@PathVariable Long id) {
        Long userId = getUserId();
        addressService.setDefaultAddress(userId, id);
        return R.success();
    }
}