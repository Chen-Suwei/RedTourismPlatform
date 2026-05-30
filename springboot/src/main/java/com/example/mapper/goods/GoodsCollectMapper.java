package com.example.mapper.goods;

import com.example.entity.goods.GoodsCollect;

import java.util.List;

/**
 * 操作goodsCollect相关数据接口
*/
public interface GoodsCollectMapper {

    /**
      * 新增
    */
    int insert(GoodsCollect goodsCollect);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(GoodsCollect goodsCollect);

    /**
      * 根据ID查询
    */
    GoodsCollect selectById(Integer id);

    /**
      * 查询所有
    */
    List<GoodsCollect> selectAll(GoodsCollect goodsCollect);

}