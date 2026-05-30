package com.example.mapper.scenic;

import com.example.entity.scenic.Theme;

import java.util.List;

/**
 * 操作theme相关数据接口
*/
public interface ThemeMapper {

    /**
      * 新增
    */
    int insert(Theme theme);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(Theme theme);

    /**
      * 根据ID查询
    */
    Theme selectById(Integer id);

    /**
      * 查询所有
    */
    List<Theme> selectAll(Theme theme);

}