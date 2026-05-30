package com.example.controller.comment;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.common.Result;
import com.example.entity.comment.GoodsComment;
import com.example.service.comment.GoodsCommentService;
import com.github.pagehelper.PageInfo;

import jakarta.annotation.Resource;

@RestController
@RequestMapping("/goodsComment")
public class GoodsCommentController {

    @Resource
    private GoodsCommentService goodsCommentService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody GoodsComment goodsComment) {
        goodsCommentService.add(goodsComment);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        goodsCommentService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody GoodsComment goodsComment) {
        goodsCommentService.updateById(goodsComment);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        GoodsComment goodsComment = goodsCommentService.selectById(id);
        return Result.success(goodsComment);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(GoodsComment goodsComment) {
        List<GoodsComment> list = goodsCommentService.selectAll(goodsComment);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(GoodsComment goodsComment,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<GoodsComment> page = goodsCommentService.selectPage(goodsComment, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 根据商品ID查询评论
     */
    @GetMapping("/selectByGoodsId/{goodsId}")
    public Result selectByGoodsId(@PathVariable Integer goodsId) {
        List<GoodsComment> list = goodsCommentService.selectByGoodsId(goodsId);
        return Result.success(list);
    }

    /**
     * 根据订单ID查询评论
     */
    @GetMapping("/selectByOrderId/{orderId}")
    public Result selectByOrderId(@PathVariable Integer orderId) {
        List<GoodsComment> list = goodsCommentService.selectByOrderId(orderId);
        return Result.success(list);
    }

    /**
     * 查询用户对某商品在某订单的评价
     */
    @GetMapping("/selectByUserAndGoods")
    public Result selectByUserAndGoods(@RequestParam Integer userId,
                                        @RequestParam Integer goodsId,
                                        @RequestParam Integer orderId) {
        List<GoodsComment> list = goodsCommentService.selectByUserAndGoods(userId, goodsId, orderId);
        return Result.success(list);
    }
}
