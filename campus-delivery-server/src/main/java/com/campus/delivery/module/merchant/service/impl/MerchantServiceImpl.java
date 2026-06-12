package com.campus.delivery.module.merchant.service.impl;

import com.campus.delivery.common.BusinessException;
import com.campus.delivery.config.JwtUtils;
import com.campus.delivery.module.user.entity.Merchant;
import com.campus.delivery.module.user.mapper.MerchantMapper;
import com.campus.delivery.module.merchant.service.MerchantService;
import com.campus.delivery.module.merchant.vo.MerchantListVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MerchantServiceImpl implements MerchantService {

    @Resource
    private MerchantMapper merchantMapper;

    @Resource
    private JwtUtils jwtUtils;

    @Resource
    private HttpServletRequest request;

    @Override
    public List<MerchantListVO> getMerchantList() {
        List<Merchant> merchants = merchantMapper.selectList(new LambdaQueryWrapper<Merchant>()
                .eq(Merchant::getStatus, 1));
        
        return merchants.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public List<MerchantListVO> getHotMerchantList(Integer limit) {
        List<Merchant> merchants = merchantMapper.selectList(new LambdaQueryWrapper<Merchant>()
                .eq(Merchant::getStatus, 1)
                .orderByDesc(Merchant::getRating)
                .last("LIMIT " + limit));
        
        return merchants.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public Merchant getMerchantInfo() {
        Long userId = (Long) request.getAttribute("userId");
        Merchant merchant = merchantMapper.selectOne(new LambdaQueryWrapper<Merchant>()
                .eq(Merchant::getUserId, userId));
        
        if (merchant == null) {
            throw new BusinessException("商家信息不存在");
        }
        
        return merchant;
    }

    @Override
    public Merchant updateMerchantInfo(Merchant merchant) {
        Long userId = (Long) request.getAttribute("userId");
        Merchant existing = merchantMapper.selectOne(new LambdaQueryWrapper<Merchant>()
                .eq(Merchant::getUserId, userId));
        
        if (existing == null) {
            throw new BusinessException("商家信息不存在");
        }
        
        if (merchant.getShopName() != null) {
            existing.setShopName(merchant.getShopName());
        }
        if (merchant.getAddress() != null) {
            existing.setAddress(merchant.getAddress());
        }
        if (merchant.getCategory() != null) {
            existing.setCategory(merchant.getCategory());
        }
        if (merchant.getDescription() != null) {
            existing.setDescription(merchant.getDescription());
        }
        if (merchant.getAvatar() != null) {
            existing.setAvatar(merchant.getAvatar());
        }
        
        merchantMapper.updateById(existing);
        return existing;
    }

    private MerchantListVO convertToVO(Merchant merchant) {
        MerchantListVO vo = new MerchantListVO();
        vo.setId(merchant.getId());
        vo.setMerchantName(merchant.getMerchantName());
        vo.setShopName(merchant.getShopName());
        vo.setAddress(merchant.getAddress());
        vo.setCategory(merchant.getCategory());
        vo.setDescription(merchant.getDescription());
        vo.setAvatar(merchant.getAvatar());
        vo.setRating(merchant.getRating() != null ? merchant.getRating() : new BigDecimal("5.0"));
        vo.setReviewCount(merchant.getReviewCount() != null ? merchant.getReviewCount() : 0);
        vo.setDeliveryTime(20);
        return vo;
    }
}