package com.example.controller.ticket;

import com.example.common.Result;
import com.example.entity.ticket.TicketType;
import com.example.service.ticket.TicketTypeService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理员前端操作接口
 **/
@RestController
@RequestMapping("/ticketType")
public class TicketTypeController {

    @Resource
    private TicketTypeService ticketTypeService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody TicketType ticketType) {
        ticketTypeService.add(ticketType);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        ticketTypeService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody TicketType ticketType) {
        ticketTypeService.updateById(ticketType);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        TicketType ticketType = ticketTypeService.selectById(id);
        return Result.success(ticketType);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(TicketType ticketType) {
        List<TicketType> list = ticketTypeService.selectAll(ticketType);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(TicketType ticketType,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<TicketType> page = ticketTypeService.selectPage(ticketType, pageNum, pageSize);
        return Result.success(page);
    }

}