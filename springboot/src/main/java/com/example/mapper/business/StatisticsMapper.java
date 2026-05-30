package com.example.mapper.business;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface StatisticsMapper {

    @Select("SELECT COUNT(*) FROM orders")
    Long countTotalOrders();

    @Select("SELECT COALESCE(SUM(total), 0) FROM orders WHERE status = '已支付'")
    BigDecimal sumTotalAmount();

    @Select("SELECT COUNT(*) FROM user")
    Long countTotalUsers();

    /**
     * 获取最近 days 天的每日订单数和金额
     */
    @Select("SELECT DATE(time) AS day, COUNT(*) AS orderCount, COALESCE(SUM(total),0) AS amount " +
            "FROM orders " +
            "WHERE time >= DATE_SUB(CURDATE(), INTERVAL #{days} DAY) " +
            "GROUP BY DATE(time) " +
            "ORDER BY day ASC")
    List<Map<String, Object>> selectDailyOrderStats(@Param("days") Integer days);

    /**
     * 订单状态分布
     */
    @Select("SELECT status, COUNT(*) AS count FROM orders GROUP BY status")
    List<Map<String, Object>> selectOrderStatusDistribution();

    /**
     * 订单类型分布：商品订单数、门票订单数
     */
    @Select("SELECT " +
            "(SELECT COUNT(DISTINCT order_id) FROM goods_order_detail) AS goodsOrderCount, " +
            "(SELECT COUNT(DISTINCT order_id) FROM ticket_order_detail) AS ticketOrderCount")
    Map<String, Object> selectOrderTypeDistribution();
}