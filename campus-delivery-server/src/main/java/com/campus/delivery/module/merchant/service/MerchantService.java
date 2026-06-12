package com.campus.delivery.module.merchant.service;

import com.campus.delivery.module.merchant.vo.MerchantListVO;
import com.campus.delivery.module.user.entity.Merchant;

import java.util.List;

public interface MerchantService {

    List<MerchantListVO> getMerchantList();
    
    List<MerchantListVO> getHotMerchantList(Integer limit);
    
    Merchant getMerchantInfo();
    
    Merchant updateMerchantInfo(Merchant merchant);
}