package com.campus.delivery.module.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.delivery.module.user.entity.Address;

import java.util.List;

public interface AddressService extends IService<Address> {

    List<Address> getAddressesByUserId(Long userId);

    Address addAddress(Long userId, Address address);

    Address updateAddress(Long userId, Long id, Address address);

    void deleteAddress(Long userId, Long id);

    void setDefaultAddress(Long userId, Long id);
}