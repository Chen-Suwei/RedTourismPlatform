package com.example.controller.goods;

import com.example.common.Result;
import com.example.entity.goods.GoodsCollect;
import com.example.service.goods.GoodsCollectService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理员前端操作接口
 **/
@RestController
@RequestMapping("/goodsCollect")
public class GoodsCollectController {

    @Resource
    private GoodsCollectService goodsCollectService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody GoodsCollect goodsCollect) {
        goodsCollectService.add(goodsCollect);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        goodsCollectService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody GoodsCollect goodsCollect) {
        goodsCollectService.updateById(goodsCollect);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        GoodsCollect goodsCollect = goodsCollectService.selectById(id);
        return Result.success(goodsCollect);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(GoodsCollect goodsCollect) {
        List<GoodsCollect> list = goodsCollectService.selectAll(goodsCollect);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(GoodsCollect goodsCollect,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<GoodsCollect> page = goodsCollectService.selectPage(goodsCollect, pageNum, pageSize);
        return Result.success(page);
    }

}