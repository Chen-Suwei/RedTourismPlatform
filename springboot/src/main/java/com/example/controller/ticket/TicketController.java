package com.example.controller.ticket;

import com.example.common.Result;
import com.example.entity.ticket.Ticket;
import com.example.service.ticket.TicketService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理员前端操作接口
 **/
@RestController
@RequestMapping("/ticket")
public class TicketController {

    @Resource
    private TicketService ticketService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody Ticket ticket) {
        ticketService.add(ticket);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        ticketService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody Ticket ticket) {
        ticketService.updateById(ticket);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Ticket ticket = ticketService.selectById(id);
        return Result.success(ticket);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(Ticket ticket) {
        List<Ticket> list = ticketService.selectAll(ticket);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(Ticket ticket,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Ticket> page = ticketService.selectPage(ticket, pageNum, pageSize);
        return Result.success(page);
    }

}