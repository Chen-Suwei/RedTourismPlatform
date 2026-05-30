package com.example.service.ticket;

import com.example.mapper.ticket.TicketStatisticsMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class TicketStatisticsService {

    @Resource
    private TicketStatisticsMapper ticketStatisticsMapper;

    /**
     * 获取售票汇总统计
     * @param scenicId     景点ID（可选）
     * @param ticketTypeId 门票类型ID（可选）
     * @param dateStart    开始日期（可选）
     * @param dateEnd      结束日期（可选）
     * @return Map 包含 totalTickets, totalRevenue, dailyData, scenicData, typeData
     */
    public Map<String, Object> getTicketSummary(Integer scenicId, Integer ticketTypeId,
                                                String dateStart, String dateEnd) {
        // 总售票数和总销售额
        Map<String, Object> summary = ticketStatisticsMapper.selectTotalSummary(scenicId, ticketTypeId, dateStart, dateEnd);
        // 按日期汇总
        List<Map<String, Object>> dailyData = ticketStatisticsMapper.selectDailySummary(scenicId, ticketTypeId, dateStart, dateEnd);
        // 按景点汇总
        List<Map<String, Object>> scenicData = ticketStatisticsMapper.selectScenicSummary(scenicId, ticketTypeId, dateStart, dateEnd);
        // 按门票类型汇总
        List<Map<String, Object>> typeData = ticketStatisticsMapper.selectTypeSummary(scenicId, ticketTypeId, dateStart, dateEnd);

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("totalTickets", summary.get("totalTickets"));
        result.put("totalRevenue", summary.get("totalRevenue"));
        result.put("dailyData", dailyData);
        result.put("scenicData", scenicData);
        result.put("typeData", typeData);
        return result;
    }
}