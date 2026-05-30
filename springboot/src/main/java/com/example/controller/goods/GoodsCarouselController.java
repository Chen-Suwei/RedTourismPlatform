package com.example.controller.goods;

import com.example.common.Result;
import com.example.entity.goods.GoodsCarousel;
import com.example.service.goods.GoodsCarouselService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理员前端操作接口
 **/
@RestController
@RequestMapping("/goodsCarousel")
public class GoodsCarouselController {

    @Resource
    private GoodsCarouselService goodsCarouselService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody GoodsCarousel goodsCarousel) {
        goodsCarouselService.add(goodsCarousel);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        goodsCarouselService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody GoodsCarousel goodsCarousel) {
        goodsCarouselService.updateById(goodsCarousel);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        GoodsCarousel goodsCarousel = goodsCarouselService.selectById(id);
        return Result.success(goodsCarousel);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(GoodsCarousel goodsCarousel) {
        List<GoodsCarousel> list = goodsCarouselService.selectAll(goodsCarousel);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(GoodsCarousel goodsCarousel,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<GoodsCarousel> page = goodsCarouselService.selectPage(goodsCarousel, pageNum, pageSize);
        return Result.success(page);
    }

}