package com.example.controller.ticket;

import com.example.common.Result;
import com.example.service.ticket.TicketStatisticsService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/ticketStatistics")
public class TicketStatisticsController {

    @Resource
    private TicketStatisticsService ticketStatisticsService;

    /**
     * 获取门票销售统计
     */
    @GetMapping("/ticketSummary")
    public Result getTicketSummary(
            @RequestParam(required = false) Integer scenicId,
            @RequestParam(required = false) Integer ticketTypeId,
            @RequestParam(required = false) String dateStart,
            @RequestParam(required = false) String dateEnd) {
        Map<String, Object> data = ticketStatisticsService.getTicketSummary(scenicId, ticketTypeId, dateStart, dateEnd);
        return Result.success(data);
    }
}