package com.example.mapper.ticket;

import com.example.entity.ticket.TicketCalendar;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface TicketCalendarMapper {

    int insert(TicketCalendar record);
    int deleteById(Integer id);
    int updateById(TicketCalendar record);
    TicketCalendar selectById(Integer id);

    List<TicketCalendar> selectByTicketId(Integer ticketId);

    /** 根据门票ID和日期查询 */
    TicketCalendar selectByTicketIdAndDate(@Param("ticketId") Integer ticketId,
                                           @Param("date") String date);

    /** 扣减库存（乐观锁） */
    int decreaseAvailableCount(@Param("id") Integer id,
                               @Param("num") Integer num,
                               @Param("oldAvailable") Integer oldAvailable);

    /** 分页查询方法 */
    List<TicketCalendar> selectPageByTicketId(@Param("ticketId") Integer ticketId,
                                              @Param("dateStart") String dateStart,
                                              @Param("dateEnd") String dateEnd,
                                              @Param("dayOfWeek") String dayOfWeek);

}