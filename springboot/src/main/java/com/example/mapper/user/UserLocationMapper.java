package com.example.mapper.user;

import java.util.List;

import com.example.entity.user.UserLocation;

/**
 * 操作用户地址相关数据接口
 */
public interface UserLocationMapper {

    /**
     * 新增
     */
    int insert(UserLocation userLocation);

    /**
     * 删除
     */
    int deleteById(Integer id);

    /**
     * 修改
     */
    int updateById(UserLocation userLocation);

    /**
     * 根据ID查询
     */
    UserLocation selectById(Integer id);

    /**
     * 查询所有
     */
    List<UserLocation> selectAll(UserLocation userLocation);

    /**
     * 根据用户ID查询地址列表
     */
    List<UserLocation> selectByUserId(Integer userId);

    /**
     * 取消该用户所有地址的默认状态
     */
    int clearDefaultByUserId(Integer userId);

    /**
     * 设为默认地址
     */
    int setDefault(Integer id);
}
