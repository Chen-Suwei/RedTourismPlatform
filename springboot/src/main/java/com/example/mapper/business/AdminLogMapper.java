package com.example.mapper.business;

import java.util.List;

import com.example.entity.business.AdminLog;

public interface AdminLogMapper {

    int insert(AdminLog adminLog);

    int deleteById(Integer id);

    List<AdminLog> selectAll(AdminLog adminLog);

    AdminLog selectById(Integer id);
}
