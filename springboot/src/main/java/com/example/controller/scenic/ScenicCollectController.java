package com.example.controller.scenic;

import com.example.common.Result;
import com.example.entity.scenic.ScenicCollect;
import com.example.service.scenic.ScenicCollectService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理员前端操作接口
 **/
@RestController
@RequestMapping("/scenicCollect")
public class ScenicCollectController {

    @Resource
    private ScenicCollectService scenicCollectService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody ScenicCollect scenicCollect) {
        scenicCollectService.add(scenicCollect);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        scenicCollectService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody ScenicCollect scenicCollect) {
        scenicCollectService.updateById(scenicCollect);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        ScenicCollect scenicCollect = scenicCollectService.selectById(id);
        return Result.success(scenicCollect);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(ScenicCollect scenicCollect) {
        List<ScenicCollect> list = scenicCollectService.selectAll(scenicCollect);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(ScenicCollect scenicCollect,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<ScenicCollect> page = scenicCollectService.selectPage(scenicCollect, pageNum, pageSize);
        return Result.success(page);
    }

}