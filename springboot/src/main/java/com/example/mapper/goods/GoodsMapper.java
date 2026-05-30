package com.example.mapper.goods;

import com.example.entity.goods.Goods;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 操作goods相关数据接口
*/
public interface  GoodsMapper {

    /**
      * 新增
    */
    int insert(Goods goods);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(Goods goods);

    /**
      * 根据ID查询
    */
    Goods selectById(Integer id);

    /**
      * 查询所有
    */
    List<Goods> selectAll(Goods goods);

    // 在接口内新增方法：
    int decreaseStore(@Param("id") Integer id, @Param("num") Integer num);
    int increaseStore(@Param("id") Integer id, @Param("num") Integer num);
    int increaseSaleCount(@Param("id") Integer id, @Param("num") Integer num);
    int decreaseSaleCount(@Param("id") Integer id, @Param("num") Integer num);
}