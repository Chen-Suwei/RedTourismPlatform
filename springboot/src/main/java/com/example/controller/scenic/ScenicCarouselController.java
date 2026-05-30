package com.example.controller.scenic;

import com.example.common.Result;
import com.example.entity.scenic.ScenicCarousel;
import com.example.service.scenic.ScenicCarouselService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理员前端操作接口
 **/
@RestController
@RequestMapping("/scenicCarousel")
public class ScenicCarouselController {

    @Resource
    private ScenicCarouselService scenicCarouselService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody ScenicCarousel scenicCarousel) {
        scenicCarouselService.add(scenicCarousel);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        scenicCarouselService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody ScenicCarousel scenicCarousel) {
        scenicCarouselService.updateById(scenicCarousel);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        ScenicCarousel scenicCarousel = scenicCarouselService.selectById(id);
        return Result.success(scenicCarousel);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(ScenicCarousel scenicCarousel) {
        List<ScenicCarousel> list = scenicCarouselService.selectAll(scenicCarousel);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(ScenicCarousel scenicCarousel,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<ScenicCarousel> page = scenicCarouselService.selectPage(scenicCarousel, pageNum, pageSize);
        return Result.success(page);
    }

}