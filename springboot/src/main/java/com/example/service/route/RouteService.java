package com.example.service.route;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.example.entity.route.Route;
import com.example.entity.route.RouteScenic;
import com.example.mapper.route.RouteMapper;
import com.example.mapper.route.RouteScenicMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

@Service
public class RouteService {

    @Autowired
    private RouteMapper routeMapper;

    @Autowired
    private RouteScenicMapper routeScenicMapper;

    /**
     * 前台分页查询
     */
    public PageInfo<Route> selectPage(Integer pageNum, Integer pageSize, String name, String mode, String recommend, String status) {
        // 设置分页
        PageHelper.startPage(pageNum, pageSize);

        // 构建查询条件
        Route route = new Route();
        if (StringUtils.hasText(name)) {
            route.setName(name);
        }
        if (StringUtils.hasText(mode)) {
            route.setMode(mode);
        }
        if (StringUtils.hasText(recommend)) {
            route.setRecommend(recommend);
        }
        if (StringUtils.hasText(status)) {
            route.setStatus(status);
        } else {
            // 前台默认只显示已通过的路线
            route.setStatus("通过");
        }

        // 执行查询
        List<Route> list = routeMapper.selectAll(route);
        return new PageInfo<>(list);
    }

    /**
     * 后台管理分页查询
     */
    public PageInfo<Route> adminSelectPage(Integer pageNum, Integer pageSize, Route route) {
        PageHelper.startPage(pageNum, pageSize);
        List<Route> list = routeMapper.selectAll(route);
        return new PageInfo<>(list);
    }

    /**
     * 根据ID查询详情
     */
    public Route selectById(Integer id) {
        return routeMapper.selectById(id);
    }

    /**
     * 新增路线
     */
    @Transactional(rollbackFor = Exception.class)
    public void add(Route route) {
        // 1. 保存路线基本信息
        route.setName(route.getName());
        route.setUserId(route.getUserId());
        route.setDescription(route.getDescription());
        route.setMode(route.getMode());
        route.setHours(route.getHours());
        route.setDistance(route.getDistance());
        route.setStatus(route.getStatus() != null ? route.getStatus() : "待审核");
        route.setRecommend(route.getRecommend() != null ? route.getRecommend() : "否");
        route.setVisitCount(0);

        // 设置创建时间
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        route.setCreatedTime(sdf.format(new Date()));

        routeMapper.insert(route);

        // 2. 保存路线关联的景点
        if (route.getScenicList() != null && !route.getScenicList().isEmpty()) {
            for (RouteScenic scenic : route.getScenicList()) {
                RouteScenic routeScenic = new RouteScenic();
                routeScenic.setRouteId(route.getId());
                routeScenic.setScenicId(scenic.getScenicId());
                routeScenic.setOrder(scenic.getOrder());
                routeScenic.setStay(scenic.getStay());
                routeScenic.setArrive(scenic.getArrive());

                routeScenicMapper.insert(routeScenic);
            }
        }

        // 3. 更新路线的总耗时和距离
        updateRouteStats(route.getId());
    }

    /**
     * 更新路线
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(Route routeDTO) {
        // 1. 更新路线基本信息
        Route route = new Route();
        route.setId(routeDTO.getId());
        route.setName(routeDTO.getName());
        route.setUserId(routeDTO.getUserId());
        route.setDescription(routeDTO.getDescription());
        route.setMode(routeDTO.getMode());
        route.setHours(routeDTO.getHours());
        route.setDistance(routeDTO.getDistance());
        route.setStatus(routeDTO.getStatus());
        route.setRecommend(routeDTO.getRecommend());

        routeMapper.updateById(route);

        // 2. 删除原有的景点关联
        routeScenicMapper.deleteByRouteId(routeDTO.getId());

        // 3. 重新插入新的景点关联
        if (route.getScenicList() != null && !route.getScenicList().isEmpty()) {
            for (RouteScenic scenic : route.getScenicList()) {
                RouteScenic routeScenic = new RouteScenic();
                routeScenic.setRouteId(route.getId());
                routeScenic.setScenicId(scenic.getScenicId());
                routeScenic.setOrder(scenic.getOrder());
                routeScenic.setStay(scenic.getStay());
                routeScenic.setArrive(scenic.getArrive());

                routeScenicMapper.insert(routeScenic);
            }
        }

        // 4. 更新路线的总耗时和距离
        updateRouteStats(route.getId());
    }

    /**
     * 删除路线
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer id) {
        // 删除关联的景点
        routeScenicMapper.deleteByRouteId(id);
        // 删除路线本身
        routeMapper.deleteById(id);
    }

    /**
     * 更新状态
     */
    public void updateStatus(Integer id, String status) {
        Route route = new Route();
        route.setId(id);
        route.setStatus(status);
        routeMapper.updateById(route);
    }

    /**
     * 更新推荐状态
     */
    public void updateRecommend(Integer id, String recommend) {
        Route route = new Route();
        route.setId(id);
        route.setRecommend(recommend);
        routeMapper.updateById(route);
    }

    /**
     * 增加浏览量
     */
    public void increaseVisitCount(Integer id) {
        routeMapper.increaseVisitCount(id);
    }

    /**
     * 更新路线的总耗时和距离
     */
    private void updateRouteStats(Integer routeId) {
        // 查询路线关联的所有景点
        List<RouteScenic> scenicList = routeScenicMapper.selectByRouteIdWithScenic(routeId);

        if (scenicList == null || scenicList.isEmpty()) {
            return;
        }

        BigDecimal totalHours = BigDecimal.ZERO;
        double totalDistance = 0.0;

        // 计算总耗时（停留时间 + 路程时间）
        for (int i = 0; i < scenicList.size(); i++) {
            RouteScenic item = scenicList.get(i);

            // 停留时间转换为小时
            if (item.getStay() != null) {
                totalHours = totalHours.add(BigDecimal.valueOf(item.getStay() / 60.0));
            }

            // 路程时间（从上一站到达的时间）
            if (i > 0 && item.getArrive() != null) {
                totalHours = totalHours.add(BigDecimal.valueOf(item.getArrive() / 60.0));
            }

            // 计算距离（需要使用高德地图API，这里简化处理）
            // 实际应用中应该调用高德地图API计算两点之间的距离
            if (i > 0) {
                RouteScenic prevItem = scenicList.get(i - 1);
                if (prevItem.getLongitude() != null && prevItem.getLatitude() != null &&
                        item.getLongitude() != null && item.getLatitude() != null) {
                    // 简单估算距离（实际应该调用高德API）
                    double distance = calculateDistance(
                            prevItem.getLatitude(), prevItem.getLongitude(),
                            item.getLatitude(), item.getLongitude()
                    );
                    totalDistance += distance;
                }
            }
        }

        // 更新路线表
        Route route = new Route();
        route.setId(routeId);
        route.setHours(totalHours.setScale(1, java.math.RoundingMode.HALF_UP));
        route.setDistance(Math.round(totalDistance * 10) / 10.0); // 保留一位小数
        routeMapper.updateById(route);
    }

    /**
     * 计算两点之间的距离（Haversine公式）
     */
    private double calculateDistance(double lat1, double lng1, double lat2, double lng2) {
        double R = 6371; // 地球半径（公里）
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    /**
     * 根据用户ID分页查询
     */
    public PageInfo<Route> selectByUser(Integer pageNum, Integer pageSize, Integer userId,
                                        String name, String mode, String status) {
        PageHelper.startPage(pageNum, pageSize);

        Route route = new Route();
        route.setUserId(userId);
        if (StringUtils.hasText(name)) {
            route.setName(name);
        }
        if (StringUtils.hasText(mode)) {
            route.setMode(mode);
        }
        if (StringUtils.hasText(status)) {
            route.setStatus(status);
        }

        List<Route> list = routeMapper.selectByUser(route);
        return new PageInfo<>(list);
    }
}