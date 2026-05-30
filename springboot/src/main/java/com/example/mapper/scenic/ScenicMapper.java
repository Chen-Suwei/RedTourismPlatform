package com.example.mapper.scenic;

import com.example.entity.scenic.Scenic;

import java.util.List;

/**
 * 操作scenic相关数据接口
*/
public interface  ScenicMapper {

    /**
      * 新增
    */
    int insert(Scenic scenic);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(Scenic scenic);

    /**
      * 根据ID查询
    */
    Scenic selectById(Integer id);

    /**
      * 查询所有
    */
    List<Scenic> selectAll(Scenic scenic);

    long countAll(Scenic scenic);

    List<java.util.Map<String, Object>> selectAvgRatingGroupByScenic();

}