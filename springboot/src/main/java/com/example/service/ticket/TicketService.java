package com.example.service.ticket;

import cn.hutool.core.date.DateUtil;
import com.example.entity.ticket.Ticket;
import com.example.mapper.ticket.TicketMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 管理员业务处理
 **/
@Service
public class TicketService {

    @Resource
    private TicketMapper ticketMapper;

    /**
     * 新增
     */
    public void add(Ticket ticket) {
        ticket.setCreatTime(DateUtil.now());
        ticketMapper.insert(ticket);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        ticketMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(Ticket ticket) {
        ticketMapper.updateById(ticket);
    }

    /**
     * 根据ID查询
     */
    public Ticket selectById(Integer id) {
        return ticketMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Ticket> selectAll(Ticket ticket) {
        return ticketMapper.selectAll(ticket);
    }

    /**
     * 分页查询
     */
    public PageInfo<Ticket> selectPage(Ticket ticket, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Ticket> list = ticketMapper.selectAll(ticket);
        return PageInfo.of(list);
    }

}