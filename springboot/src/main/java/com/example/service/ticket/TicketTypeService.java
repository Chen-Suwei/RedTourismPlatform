package com.example.service.ticket;

import com.example.entity.ticket.TicketType;
import com.example.mapper.ticket.TicketTypeMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 管理员业务处理
 **/
@Service
public class TicketTypeService {

    @Resource
    private TicketTypeMapper ticketTypeMapper;

    /**
     * 新增
     */
    public void add(TicketType ticketType) {
        ticketTypeMapper.insert(ticketType);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        ticketTypeMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(TicketType ticketType) {
        ticketTypeMapper.updateById(ticketType);
    }

    /**
     * 根据ID查询
     */
    public TicketType selectById(Integer id) {
        return ticketTypeMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<TicketType> selectAll(TicketType ticketType) {
        return ticketTypeMapper.selectAll(ticketType);
    }

    /**
     * 分页查询
     */
    public PageInfo<TicketType> selectPage(TicketType ticketType, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<TicketType> list = ticketTypeMapper.selectAll(ticketType);
        return PageInfo.of(list);
    }

}