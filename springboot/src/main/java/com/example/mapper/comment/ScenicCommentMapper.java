package com.example.mapper.comment;

import java.util.List;

import com.example.entity.comment.ScenicComment;

/**
 * 操作scenicComment相关数据接口
*/
public interface ScenicCommentMapper {

    /**
      * 新增
    */
    int insert(ScenicComment scenicComment);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(ScenicComment scenicComment);

    /**
      * 根据ID查询
    */
    ScenicComment selectById(Integer id);

    /**
      * 查询所有
    */
    List<ScenicComment> selectAll(ScenicComment scenicComment);

}