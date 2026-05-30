package com.example.controller.article;

import com.example.common.Result;
import com.example.entity.article.ArticleCarousel;
import com.example.service.article.ArticleCarouselService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理员前端操作接口
 **/
@RestController
@RequestMapping("/articleCarousel")
public class ArticleCarouselController {

    @Resource
    private ArticleCarouselService articleCarouselService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody ArticleCarousel articleCarousel) {
        articleCarouselService.add(articleCarousel);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        articleCarouselService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody ArticleCarousel articleCarousel) {
        articleCarouselService.updateById(articleCarousel);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        ArticleCarousel articleCarousel = articleCarouselService.selectById(id);
        return Result.success(articleCarousel);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(ArticleCarousel articleCarousel) {
        List<ArticleCarousel> list = articleCarouselService.selectAll(articleCarousel);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(ArticleCarousel articleCarousel,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<ArticleCarousel> page = articleCarouselService.selectPage(articleCarousel, pageNum, pageSize);
        return Result.success(page);
    }

}