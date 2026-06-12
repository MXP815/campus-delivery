package com.campus.delivery.module.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.delivery.common.BusinessException;
import com.campus.delivery.module.user.entity.Address;
import com.campus.delivery.module.user.mapper.AddressMapper;
import com.campus.delivery.module.user.service.AddressService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AddressServiceImpl extends ServiceImpl<AddressMapper, Address> implements AddressService {

    @Resource
    private AddressMapper addressMapper;

    @Override
    public List<Address> getAddressesByUserId(Long userId) {
        return addressMapper.selectByUserId(userId);
    }

    @Override
    @Transactional
    public Address addAddress(Long userId, Address address) {
        address.setUserId(userId);
        address.setCreatedAt(LocalDateTime.now());
        address.setUpdatedAt(LocalDateTime.now());
        address.setDeleted(0);
        
        if (address.getIsDefault() == null) {
            address.setIsDefault(0);
        }
        
        if (address.getIsDefault() == 1) {
            addressMapper.resetDefault(userId);
        }
        
        addressMapper.insert(address);
        return address;
    }

    @Override
    @Transactional
    public Address updateAddress(Long userId, Long id, Address address) {
        Address existing = addressMapper.selectById(id);
        if (existing == null || !existing.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }
        
        if (address.getName() != null) {
            existing.setName(address.getName());
        }
        if (address.getPhone() != null) {
            existing.setPhone(address.getPhone());
        }
        if (address.getProvince() != null) {
            existing.setProvince(address.getProvince());
        }
        if (address.getCity() != null) {
            existing.setCity(address.getCity());
        }
        if (address.getDistrict() != null) {
            existing.setDistrict(address.getDistrict());
        }
        if (address.getDetail() != null) {
            existing.setDetail(address.getDetail());
        }
        if (address.getIsDefault() != null) {
            if (address.getIsDefault() == 1) {
                addressMapper.resetDefault(userId);
            }
            existing.setIsDefault(address.getIsDefault());
        }
        
        existing.setUpdatedAt(LocalDateTime.now());
        addressMapper.updateById(existing);
        return existing;
    }

    @Override
    public void deleteAddress(Long userId, Long id) {
        Address address = addressMapper.selectById(id);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }
        address.setDeleted(1);
        address.setUpdatedAt(LocalDateTime.now());
        addressMapper.updateById(address);
    }

    @Override
    @Transactional
    public void setDefaultAddress(Long userId, Long id) {
        Address address = addressMapper.selectById(id);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }
        
        addressMapper.resetDefault(userId);
        address.setIsDefault(1);
        address.setUpdatedAt(LocalDateTime.now());
        addressMapper.updateById(address);
    }
}