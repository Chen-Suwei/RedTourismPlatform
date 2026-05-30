package com.example.service.business;

import cn.hutool.core.date.DateUtil;
import com.example.entity.business.TransactionFlow;
import com.example.mapper.business.TransactionFlowMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TransactionFlowService {
    @Resource private TransactionFlowMapper transactionFlowMapper;

    public void add(TransactionFlow flow) {
        flow.setCreateTime(DateUtil.now());
        if (flow.getStatus() == null) flow.setStatus("成功");
        transactionFlowMapper.insert(flow);
    }

    public void deleteById(Integer id) { transactionFlowMapper.deleteById(id); }
    public TransactionFlow selectById(Integer id) { return transactionFlowMapper.selectById(id); }
    public List<TransactionFlow> selectAll(TransactionFlow flow) { return transactionFlowMapper.selectAll(flow); }

    public PageInfo<TransactionFlow> selectPage(TransactionFlow flow, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<TransactionFlow> list = transactionFlowMapper.selectAll(flow);
        return PageInfo.of(list);
    }
}
