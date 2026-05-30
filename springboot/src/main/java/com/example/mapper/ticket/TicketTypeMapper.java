package com.example.mapper.ticket;

import com.example.entity.ticket.TicketType;

import java.util.List;

/**
 * 操作ticketType相关数据接口
*/
public interface TicketTypeMapper {

    /**
      * 新增
    */
    int insert(TicketType ticketType);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(TicketType ticketType);

    /**
      * 根据ID查询
    */
    TicketType selectById(Integer id);

    /**
      * 查询所有
    */
    List<TicketType> selectAll(TicketType ticketType);

}