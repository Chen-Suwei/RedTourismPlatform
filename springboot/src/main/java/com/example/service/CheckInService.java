package com.example.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.entity.CheckIn;
import com.example.mapper.CheckInMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import cn.hutool.core.date.DateUtil;
import jakarta.annotation.Resource;

/**
 * 管理员业务处理
 **/
@Service
public class CheckInService {

    @Resource
    private CheckInMapper checkInMapper;

    /**
     * 新增
     */
    public void add(CheckIn checkIn) {
        checkIn.setTime(DateUtil.now());
        checkInMapper.insert(checkIn);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        checkInMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(CheckIn checkIn) {
        checkInMapper.updateById(checkIn);
    }

    /**
     * 根据ID查询
     */
    public CheckIn selectById(Integer id) {
        return checkInMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<CheckIn> selectAll(CheckIn checkIn) {
        return checkInMapper.selectAll(checkIn);
    }

    /**
     * 分页查询
     */
    public PageInfo<CheckIn> selectPage(CheckIn checkIn, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<CheckIn> list = checkInMapper.selectAll(checkIn);
        return PageInfo.of(list);
    }

}