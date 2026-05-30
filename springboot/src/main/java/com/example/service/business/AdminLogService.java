package com.example.service.business;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.entity.business.AdminLog;
import com.example.mapper.business.AdminLogMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import cn.hutool.core.date.DateUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;

@Service
public class AdminLogService {

    @Resource
    private AdminLogMapper adminLogMapper;

    /**
     * 记录管理员操作日志
     */
    public void log(Integer adminId, String adminName, String action, String target, String detail, HttpServletRequest request) {
        AdminLog log = new AdminLog();
        log.setAdminId(adminId);
        log.setAdminName(adminName);
        log.setAction(action);
        log.setTarget(target);
        log.setDetail(detail);
        log.setIp(request != null ? request.getRemoteAddr() : "unknown");
        log.setCreateTime(DateUtil.now());
        adminLogMapper.insert(log);
    }

    public void deleteById(Integer id) {
        adminLogMapper.deleteById(id);
    }

    public AdminLog selectById(Integer id) {
        return adminLogMapper.selectById(id);
    }

    public List<AdminLog> selectAll(AdminLog adminLog) {
        return adminLogMapper.selectAll(adminLog);
    }

    public PageInfo<AdminLog> selectPage(AdminLog adminLog, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<AdminLog> list = adminLogMapper.selectAll(adminLog);
        return PageInfo.of(list);
    }
}
