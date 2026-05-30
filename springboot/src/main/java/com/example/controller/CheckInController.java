package com.example.controller;

import com.example.common.Result;
import com.example.entity.CheckIn;
import com.example.service.CheckInService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理员前端操作接口
 **/
@RestController
@RequestMapping("/checkIn")
public class CheckInController {

    @Resource
    private CheckInService checkInService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody CheckIn checkIn) {
        checkInService.add(checkIn);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        checkInService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody CheckIn checkIn) {
        checkInService.updateById(checkIn);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        CheckIn checkIn = checkInService.selectById(id);
        return Result.success(checkIn);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(CheckIn checkIn) {
        List<CheckIn> list = checkInService.selectAll(checkIn);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(CheckIn checkIn,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<CheckIn> page = checkInService.selectPage(checkIn, pageNum, pageSize);
        return Result.success(page);
    }

}