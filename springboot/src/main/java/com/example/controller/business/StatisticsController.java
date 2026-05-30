package com.example.controller.business;

import com.example.common.Result;
import com.example.service.business.StatisticsService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Resource
    private StatisticsService statisticsService;

    /**
     * 概览数据：总订单数、总金额、总用户数
     */
    @GetMapping("/overview")
    public Result overview() {
        Map<String, Object> data = statisticsService.getOverview();
        return Result.success(data);
    }

    /**
     * 每日订单统计（订单数和金额）
     * @param days 最近几天，默认7
     */
    @GetMapping("/dailyOrderStats")
    public Result dailyOrderStats(@RequestParam(defaultValue = "7") Integer days) {
        return Result.success(statisticsService.getDailyOrderStats(days));
    }

    /**
     * 订单状态分布
     */
    @GetMapping("/orderStatusDistribution")
    public Result orderStatusDistribution() {
        return Result.success(statisticsService.getOrderStatusDistribution());
    }

    /**
     * 订单类型分布（商品订单 vs 门票订单）
     */
    @GetMapping("/orderTypeDistribution")
    public Result orderTypeDistribution() {
        return Result.success(statisticsService.getOrderTypeDistribution());
    }
}