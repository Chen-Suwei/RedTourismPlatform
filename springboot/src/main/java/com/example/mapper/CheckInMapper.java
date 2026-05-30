package com.example.mapper;

import com.example.entity.CheckIn;

import java.util.List;

/**
 * 操作checkIn相关数据接口
*/
public interface CheckInMapper {

    /**
      * 新增
    */
    int insert(CheckIn checkIn);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(CheckIn checkIn);

    /**
      * 根据ID查询
    */
    CheckIn selectById(Integer id);

    /**
      * 查询所有
    */
    List<CheckIn> selectAll(CheckIn checkIn);

}