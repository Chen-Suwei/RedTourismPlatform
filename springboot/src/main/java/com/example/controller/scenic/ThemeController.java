package com.example.controller.scenic;

import com.example.common.Result;
import com.example.entity.scenic.Theme;
import com.example.service.scenic.ThemeService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理员前端操作接口
 **/
@RestController
@RequestMapping("/theme")
public class ThemeController {

    @Resource
    private ThemeService themeService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody Theme theme) {
        themeService.add(theme);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        themeService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody Theme theme) {
        themeService.updateById(theme);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Theme theme = themeService.selectById(id);
        return Result.success(theme);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(Theme theme) {
        List<Theme> list = themeService.selectAll(theme);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(Theme theme,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Theme> page = themeService.selectPage(theme, pageNum, pageSize);
        return Result.success(page);
    }

}