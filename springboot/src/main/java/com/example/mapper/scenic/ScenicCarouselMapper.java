package com.example.mapper.scenic;

import com.example.entity.scenic.ScenicCarousel;

import java.util.List;

/**
 * 操作scenicCarousel相关数据接口
*/
public interface ScenicCarouselMapper {

    /**
      * 新增
    */
    int insert(ScenicCarousel scenicCarousel);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(ScenicCarousel scenicCarousel);

    /**
      * 根据ID查询
    */
    ScenicCarousel selectById(Integer id);

    /**
      * 查询所有
    */
    List<ScenicCarousel> selectAll(ScenicCarousel scenicCarousel);

}