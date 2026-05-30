package com.example.mapper.comment;

import com.example.entity.comment.ArticleComment;

import java.util.List;

/**
 * 操作articleComment相关数据接口
*/
public interface ArticleCommentMapper {

    /**
      * 新增
    */
    int insert(ArticleComment articleComment);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(ArticleComment articleComment);

    /**
      * 根据ID查询
    */
    ArticleComment selectById(Integer id);

    /**
      * 查询所有
    */
    List<ArticleComment> selectAll(ArticleComment articleComment);

}