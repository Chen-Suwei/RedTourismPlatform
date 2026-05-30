package com.example.mapper.scenic;

import com.example.entity.scenic.ScenicLocation;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 操作scenicLocation相关数据接口
*/
public interface ScenicLocationMapper {

    /**
      * 新增
    */
    int insert(ScenicLocation scenicLocation);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(ScenicLocation scenicLocation);

    /**
      * 根据ID查询
    */
    ScenicLocation selectById(Integer id);

    /**
      * 查询所有
    */
    List<ScenicLocation> selectAll(ScenicLocation scenicLocation);

    @Select("select * from scenicLocation where goods_id = #{goodsId} and user_id = #{userId}")
    ScenicLocation selectByGoodsIdAndUserId(@Param("goodsId") Integer goodsId, @Param("userId") Integer userId);

    @Delete("delete from scenicLocation where goods_id = #{goodsId}")
    void deleteByGoodsId(Integer goodsId);
}