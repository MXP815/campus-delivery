package com.campus.delivery.module.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.delivery.module.user.dto.LoginDTO;
import com.campus.delivery.module.user.dto.MerchantRegisterDTO;
import com.campus.delivery.module.user.dto.RegisterDTO;
import com.campus.delivery.module.user.dto.RiderRegisterDTO;
import com.campus.delivery.module.user.entity.User;
import com.campus.delivery.module.user.vo.LoginVO;

import java.math.BigDecimal;

public interface UserService extends IService<User> {

    LoginVO login(LoginDTO dto);

    void register(RegisterDTO dto);

    void riderRegister(RiderRegisterDTO dto);

    void merchantRegister(MerchantRegisterDTO dto);

    LoginVO getLoginInfo();
    
    void updateUser(User user);
    
    void logout();
    
    BigDecimal recharge(BigDecimal amount);
}
