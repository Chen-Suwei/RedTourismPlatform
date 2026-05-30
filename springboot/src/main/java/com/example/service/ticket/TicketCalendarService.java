package com.example.service.ticket;

import com.example.entity.ticket.TicketCalendar;
import com.example.mapper.ticket.TicketCalendarMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import java.util.List;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;


@Service
public class TicketCalendarService {

    @Resource
    private TicketCalendarMapper ticketCalendarMapper;

    public void add(TicketCalendar record) {
        ticketCalendarMapper.insert(record);
    }

    public void deleteById(Integer id) {
        ticketCalendarMapper.deleteById(id);
    }

    public void updateById(TicketCalendar record) {
        ticketCalendarMapper.updateById(record);
    }

    public TicketCalendar selectById(Integer id) {
        return ticketCalendarMapper.selectById(id);
    }

    public List<TicketCalendar> selectByTicketId(Integer ticketId) {
        return ticketCalendarMapper.selectByTicketId(ticketId);
    }

    /**
     * 批量新增或更新日历（按门票ID和日期覆盖）
     */
    public void batchSave(List<TicketCalendar> list) {
        for (TicketCalendar cal : list) {
            TicketCalendar exist = ticketCalendarMapper.selectByTicketIdAndDate(cal.getTicketId(), cal.getDate());
            if (exist != null) {
                cal.setId(exist.getId());
                ticketCalendarMapper.updateById(cal);
            } else {
                ticketCalendarMapper.insert(cal);
            }
        }
    }

    /**
     * 按星期批量更新（例如：周一到周五统一设置）
     */
    public void batchUpdateByDayOfWeek(List<Integer> ticketIds, List<Integer> dayOfWeeks,
                                       Integer availableCount, java.math.BigDecimal price) {
        // 具体实现：遍历 ticketIds，查询 ticket_calendar 中 date 对应的星期几匹配的记录，然后更新
        // 为了简化，这里只给出接口思路，实际可调用 Mapper 的自定义方法
    }

    public PageInfo<TicketCalendar> selectPage(Integer ticketId, String dateStart, String dateEnd,
                                               String dayOfWeek, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<TicketCalendar> list = ticketCalendarMapper.selectPageByTicketId(ticketId, dateStart, dateEnd, dayOfWeek);
        return PageInfo.of(list);
    }
}