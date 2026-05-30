package com.example.mapper.scenic;

import com.example.entity.scenic.ScenicCollect;

import java.util.List;

/**
 * 操作scenicCollect相关数据接口
*/
public interface ScenicCollectMapper {

    /**
      * 新增
    */
    int insert(ScenicCollect scenicCollect);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(ScenicCollect scenicCollect);

    /**
      * 根据ID查询
    */
    ScenicCollect selectById(Integer id);

    /**
      * 查询所有
    */
    List<ScenicCollect> selectAll(ScenicCollect scenicCollect);

}