package com.example.mapper.business;

import com.example.entity.business.Payment;
import java.util.List;

public interface PaymentMapper {
    int insert(Payment payment);
    int deleteById(Integer id);
    int updateById(Payment payment);
    Payment selectById(Integer id);
    List<Payment> selectByOrderId(Integer orderId);
    List<Payment> selectAll(Payment payment);
}