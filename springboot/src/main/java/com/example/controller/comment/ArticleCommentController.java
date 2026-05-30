package com.example.controller.comment;

import com.example.common.Result;
import com.example.entity.comment.ArticleComment;
import com.example.service.comment.ArticleCommentService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理员前端操作接口
 **/
@RestController
@RequestMapping("/articleComment")
public class ArticleCommentController {

    @Resource
    private ArticleCommentService articleCommentService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody ArticleComment articleComment) {
        articleCommentService.add(articleComment);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        articleCommentService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody ArticleComment articleComment) {
        articleCommentService.updateById(articleComment);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        ArticleComment articleComment = articleCommentService.selectById(id);
        return Result.success(articleComment);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(ArticleComment articleComment) {
        List<ArticleComment> list = articleCommentService.selectAll(articleComment);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(ArticleComment articleComment,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<ArticleComment> page = articleCommentService.selectPage(articleComment, pageNum, pageSize);
        return Result.success(page);
    }

}