package com.example.controller.comment;

import com.example.common.Result;
import com.example.entity.comment.ScenicComment;
import com.example.service.comment.ScenicCommentService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理员前端操作接口
 **/
@RestController
@RequestMapping("/scenicComment")
public class ScenicCommentController {

    @Resource
    private ScenicCommentService scenicCommentService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody ScenicComment scenicComment) {
        scenicCommentService.add(scenicComment);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        scenicCommentService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody ScenicComment scenicComment) {
        scenicCommentService.updateById(scenicComment);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        ScenicComment scenicComment = scenicCommentService.selectById(id);
        return Result.success(scenicComment);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(ScenicComment scenicComment) {
        List<ScenicComment> list = scenicCommentService.selectAll(scenicComment);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(ScenicComment scenicComment,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<ScenicComment> page = scenicCommentService.selectPage(scenicComment, pageNum, pageSize);
        return Result.success(page);
    }

}