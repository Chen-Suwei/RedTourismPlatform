package com.example.service.user;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.entity.user.UserLocation;
import com.example.mapper.user.UserLocationMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import jakarta.annotation.Resource;

@Service
public class UserLocationService {

    @Resource
    private UserLocationMapper userLocationMapper;

    /**
     * 新增地址
     */
    @Transactional
    public void add(UserLocation userLocation) {
        // 如果设置为默认地址，先清除其他默认
        if (userLocation.getIsDefault() != null && userLocation.getIsDefault() == 1) {
            userLocationMapper.clearDefaultByUserId(userLocation.getUserId());
        }
        userLocationMapper.insert(userLocation);
    }

    /**
     * 删除地址
     */
    public void deleteById(Integer id) {
        userLocationMapper.deleteById(id);
    }

    /**
     * 修改地址
     */
    @Transactional
    public void updateById(UserLocation userLocation) {
        // 如果设置为默认地址，先清除其他默认
        if (userLocation.getIsDefault() != null && userLocation.getIsDefault() == 1) {
            userLocationMapper.clearDefaultByUserId(userLocation.getUserId());
        }
        userLocationMapper.updateById(userLocation);
    }

    /**
     * 设为默认地址
     */
    @Transactional
    public void setDefault(Integer id, Integer userId) {
        userLocationMapper.clearDefaultByUserId(userId);
        userLocationMapper.setDefault(id);
    }

    /**
     * 根据ID查询
     */
    public UserLocation selectById(Integer id) {
        return userLocationMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<UserLocation> selectAll(UserLocation userLocation) {
        return userLocationMapper.selectAll(userLocation);
    }

    /**
     * 分页查询
     */
    public PageInfo<UserLocation> selectPage(UserLocation userLocation, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<UserLocation> list = userLocationMapper.selectAll(userLocation);
        return PageInfo.of(list);
    }

    /**
     * 根据用户ID查询地址列表
     */
    public List<UserLocation> selectByUserId(Integer userId) {
        return userLocationMapper.selectByUserId(userId);
    }
}
