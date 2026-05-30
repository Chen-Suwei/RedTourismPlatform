package com.example.mapper.article;

import com.example.entity.article.ArticleCarousel;

import java.util.List;

/**
 * 操作articleCarousel相关数据接口
*/
public interface ArticleCarouselMapper {

    /**
      * 新增
    */
    int insert(ArticleCarousel articleCarousel);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(ArticleCarousel articleCarousel);

    /**
      * 根据ID查询
    */
    ArticleCarousel selectById(Integer id);

    /**
      * 查询所有
    */
    List<ArticleCarousel> selectAll(ArticleCarousel articleCarousel);

}