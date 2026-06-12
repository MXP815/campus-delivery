package com.campus.delivery.module.statistics.controller;

import com.campus.delivery.common.R;
import com.campus.delivery.module.statistics.service.StatisticsService;
import com.campus.delivery.module.statistics.vo.HomeStatsVO;
import com.campus.delivery.module.statistics.vo.StatisticsVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

@Api(tags = "统计管理")
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }
    
    private Long getUserId() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return null;
        }
        HttpServletRequest request = attributes.getRequest();
        return (Long) request.getAttribute("userId");
    }
    
    private Integer getUserType() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return null;
        }
        HttpServletRequest request = attributes.getRequest();
        return (Integer) request.getAttribute("userType");
    }

    @ApiOperation("获取统计数据")
    @GetMapping
    public R<StatisticsVO> getStatistics() {
        return R.success(statisticsService.getStatistics());
    }
    
    @ApiOperation("获取首页统计信息")
    @GetMapping("/home")
    public R<HomeStatsVO> getHomeStats() {
        Long userId = getUserId();
        Integer userType = getUserType();
        return R.success(statisticsService.getHomeStats(userType, userId));
    }
}
