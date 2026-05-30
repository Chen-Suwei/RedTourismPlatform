package com.example.mapper.business;
import com.example.entity.business.TransactionFlow;
import java.util.List;
public interface TransactionFlowMapper {
    int insert(TransactionFlow flow);
    int deleteById(Integer id);
    TransactionFlow selectById(Integer id);
    List<TransactionFlow> selectAll(TransactionFlow flow);
}
