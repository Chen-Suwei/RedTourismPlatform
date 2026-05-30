package com.example.mapper.goods;

import com.example.entity.goods.GoodsCarousel;

import java.util.List;

/**
 * 操作goodsCarousel相关数据接口
*/
public interface GoodsCarouselMapper {

    /**
      * 新增
    */
    int insert(GoodsCarousel goodsCarousel);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(GoodsCarousel goodsCarousel);

    /**
      * 根据ID查询
    */
    GoodsCarousel selectById(Integer id);

    /**
      * 查询所有
    */
    List<GoodsCarousel> selectAll(GoodsCarousel goodsCarousel);

}