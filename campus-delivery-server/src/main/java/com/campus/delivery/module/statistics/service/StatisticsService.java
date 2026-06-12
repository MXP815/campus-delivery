package com.campus.delivery.module.statistics.service;

import com.campus.delivery.module.statistics.vo.HomeStatsVO;
import com.campus.delivery.module.statistics.vo.StatisticsVO;

public interface StatisticsService {

    StatisticsVO getStatistics();
    
    HomeStatsVO getHomeStats(Integer userType, Long userId);
    
    StatisticsVO getMerchantStatistics(Long merchantId);
}
