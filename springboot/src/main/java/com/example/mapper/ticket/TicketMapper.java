package com.example.mapper.ticket;

import com.example.entity.ticket.Ticket;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 操作ticket相关数据接口
*/
public interface TicketMapper {

    /**
      * 新增
    */
    int insert(Ticket ticket);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(Ticket ticket);

    /**
      * 根据ID查询
    */
    Ticket selectById(Integer id);

    /**
      * 查询所有
    */
    List<Ticket> selectAll(Ticket ticket);

    // 新增方法：
    int decreaseDailyLimit(@Param("id") Integer id, @Param("num") Integer num);

}