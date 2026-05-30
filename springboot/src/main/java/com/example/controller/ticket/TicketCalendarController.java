package com.example.controller.ticket;

import com.example.common.Result;
import com.example.entity.ticket.TicketCalendar;
import com.example.service.ticket.TicketCalendarService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ticketCalendar")
public class TicketCalendarController {

    @Resource
    private TicketCalendarService ticketCalendarService;

    @PostMapping("/add")
    public Result add(@RequestBody TicketCalendar record) {
        ticketCalendarService.add(record);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        ticketCalendarService.deleteById(id);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody TicketCalendar record) {
        ticketCalendarService.updateById(record);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        return Result.success(ticketCalendarService.selectById(id));
    }

    /**
     * 根据门票ID获取所有日历
     */
    @GetMapping("/selectByTicketId/{ticketId}")
    public Result selectByTicketId(@PathVariable Integer ticketId) {
        List<TicketCalendar> list = ticketCalendarService.selectByTicketId(ticketId);
        return Result.success(list);
    }

    /**
     * 批量保存（新增或更新）
     */
    @PostMapping("/batchSave")
    public Result batchSave(@RequestBody List<TicketCalendar> list) {
        ticketCalendarService.batchSave(list);
        return Result.success();
    }

    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam Integer ticketId,
                             @RequestParam(required = false) String dateStart,
                             @RequestParam(required = false) String dateEnd,
                             @RequestParam(required = false) String dayOfWeek,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<TicketCalendar> page = ticketCalendarService.selectPage(ticketId, dateStart, dateEnd, dayOfWeek, pageNum, pageSize);
        return Result.success(page);
    }
}