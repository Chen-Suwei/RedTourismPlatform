package com.example.service.comment;

import cn.hutool.core.date.DateUtil;
import com.example.entity.comment.ArticleComment;
import com.example.mapper.comment.ArticleCommentMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 管理员业务处理
 **/
@Service
public class ArticleCommentService {

    @Resource
    private ArticleCommentMapper articleCommentMapper;

    /**
     * 新增
     */
    public void add(ArticleComment articleComment) {
        articleComment.setTime(DateUtil.now());
        articleCommentMapper.insert(articleComment);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        articleCommentMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(ArticleComment articleComment) {
        articleCommentMapper.updateById(articleComment);
    }

    /**
     * 根据ID查询
     */
    public ArticleComment selectById(Integer id) {
        return articleCommentMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<ArticleComment> selectAll(ArticleComment articleComment) {
        return articleCommentMapper.selectAll(articleComment);
    }

    /**
     * 分页查询
     */
    public PageInfo<ArticleComment> selectPage(ArticleComment articleComment, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ArticleComment> list = articleCommentMapper.selectAll(articleComment);
        return PageInfo.of(list);
    }

}