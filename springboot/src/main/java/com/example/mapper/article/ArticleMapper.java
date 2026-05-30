package com.example.mapper.article;

import com.example.entity.article.Article;

import java.util.List;

/**
 * 操作article相关数据接口
*/
public interface ArticleMapper {

    /**
      * 新增
    */
    int insert(Article article);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(Article article);

    /**
      * 根据ID查询
    */
    Article selectById(Integer id);

    /**
      * 查询所有
    */
    List<Article> selectAll(Article article);

}