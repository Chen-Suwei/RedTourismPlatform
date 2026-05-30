package com.example.mapper.business;

import com.example.entity.business.GoodsOrderDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品订单详情Mapper接口
 */
public interface GoodsOrderDetailMapper {

    int insert(GoodsOrderDetail detail);

    int deleteById(Integer id);

    int deleteByOrderId(Integer orderId);

    int updateById(GoodsOrderDetail detail);

    GoodsOrderDetail selectById(Integer id);

    /**
     * 根据订单ID查询该订单的所有商品
     */
    List<GoodsOrderDetail> selectByOrderId(@Param("orderId") Integer orderId);
}