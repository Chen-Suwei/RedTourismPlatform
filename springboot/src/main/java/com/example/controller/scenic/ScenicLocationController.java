package com.example.controller.scenic;

import com.example.common.Result;
import com.example.entity.scenic.ScenicLocation;
import com.example.service.scenic.ScenicLocationService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理员前端操作接口
 **/
@RestController
@RequestMapping("/scenicLocation")
public class ScenicLocationController {

    @Resource
    private ScenicLocationService scenicLocationService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody ScenicLocation scenicLocation) {
        scenicLocationService.add(scenicLocation);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        scenicLocationService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody ScenicLocation scenicLocation) {
        scenicLocationService.updateById(scenicLocation);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        ScenicLocation scenicLocation = scenicLocationService.selectById(id);
        return Result.success(scenicLocation);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(ScenicLocation scenicLocation) {
        List<ScenicLocation> list = scenicLocationService.selectAll(scenicLocation);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(ScenicLocation scenicLocation,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<ScenicLocation> page = scenicLocationService.selectPage(scenicLocation, pageNum, pageSize);
        return Result.success(page);
    }

}