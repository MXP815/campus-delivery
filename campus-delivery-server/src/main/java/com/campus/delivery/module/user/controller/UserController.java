package com.campus.delivery.module.user.controller;

import com.campus.delivery.common.R;
import com.campus.delivery.module.user.dto.LoginDTO;
import com.campus.delivery.module.user.dto.MerchantRegisterDTO;
import com.campus.delivery.module.user.dto.RegisterDTO;
import com.campus.delivery.module.user.dto.RiderRegisterDTO;
import com.campus.delivery.module.user.entity.User;
import com.campus.delivery.module.user.service.UserService;
import com.campus.delivery.module.user.vo.LoginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Api(tags = "用户管理")
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @ApiOperation("用户登录")
    @PostMapping("/login")
    public R<LoginVO> login(@RequestBody @Validated LoginDTO dto) {
        return R.success(userService.login(dto));
    }

    @ApiOperation("用户注册")
    @PostMapping("/register")
    public R<Void> register(@RequestBody @Validated RegisterDTO dto) {
        userService.register(dto);
        return R.success();
    }

    @ApiOperation("获取登录信息")
    @GetMapping("/info")
    public R<LoginVO> getLoginInfo() {
        return R.success(userService.getLoginInfo());
    }

    @ApiOperation("更新用户信息")
    @PutMapping
    public R<Void> updateUser(@RequestBody User user) {
        userService.updateUser(user);
        return R.success();
    }

    @ApiOperation("用户登出")
    @PostMapping("/logout")
    public R<Void> logout() {
        userService.logout();
        return R.success();
    }

    @ApiOperation("骑手注册")
    @PostMapping("/register/rider")
    public R<Void> riderRegister(@RequestBody RiderRegisterDTO dto) {
        userService.riderRegister(dto);
        return R.success();
    }

    @ApiOperation("商家注册")
    @PostMapping("/register/merchant")
    public R<Void> merchantRegister(@RequestBody MerchantRegisterDTO dto) {
        userService.merchantRegister(dto);
        return R.success();
    }

    @ApiOperation("账户充值")
    @PostMapping("/recharge")
    public R<java.math.BigDecimal> recharge(@RequestParam BigDecimal amount) {
        return R.success(userService.recharge(amount));
    }
}
