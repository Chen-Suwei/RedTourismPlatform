package com.example.service.business;

import com.example.mapper.business.StatisticsMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatisticsService {

    @Resource
    private StatisticsMapper statisticsMapper;

    public Map<String, Object> getOverview() {
        Map<String, Object> result = new HashMap<>();
        result.put("totalOrders", statisticsMapper.countTotalOrders());
        result.put("totalAmount", statisticsMapper.sumTotalAmount() != null ? statisticsMapper.sumTotalAmount() : BigDecimal.ZERO);
        result.put("totalUsers", statisticsMapper.countTotalUsers());
        return result;
    }

    public List<Map<String, Object>> getDailyOrderStats(Integer days) {
        return statisticsMapper.selectDailyOrderStats(days);
    }

    public List<Map<String, Object>> getOrderStatusDistribution() {
        return statisticsMapper.selectOrderStatusDistribution();
    }

    public List<Map<String, Object>> getOrderTypeDistribution() {
        Map<String, Object> map = statisticsMapper.selectOrderTypeDistribution();
        List<Map<String, Object>> list = new ArrayList<>();
        if (map != null) {
            Map<String, Object> goods = new HashMap<>();
            goods.put("name", "商品订单");
            goods.put("value", map.get("goodsOrderCount"));
            list.add(goods);

            Map<String, Object> ticket = new HashMap<>();
            ticket.put("name", "门票订单");
            ticket.put("value", map.get("ticketOrderCount"));
            list.add(ticket);
        }
        return list;
    }
}