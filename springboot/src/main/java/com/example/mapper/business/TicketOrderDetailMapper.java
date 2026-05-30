package com.example.mapper.business;

import com.example.entity.business.TicketOrderDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 门票订单详情Mapper接口
 */
public interface TicketOrderDetailMapper {

    int insert(TicketOrderDetail detail);

    int deleteById(Integer id);

    int deleteByOrderId(Integer orderId);

    int updateById(TicketOrderDetail detail);

    TicketOrderDetail selectById(Integer id);

    /**
     * 根据订单ID查询该订单的所有门票
     */
    List<TicketOrderDetail> selectByOrderId(@Param("orderId") Integer orderId);
}