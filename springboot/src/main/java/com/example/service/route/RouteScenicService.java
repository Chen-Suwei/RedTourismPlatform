package com.example.service.route;

import com.example.entity.route.RouteScenic;
import com.example.mapper.route.RouteScenicMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RouteScenicService {

    @Autowired
    private RouteScenicMapper routeScenicMapper;

    /**
     * 根据路线ID查询关联的景点
     */
    public List<RouteScenic> selectByRouteId(Integer routeId) {
        return routeScenicMapper.selectByRouteIdWithScenic(routeId);
    }

    /**
     * 批量插入
     */
    public void batchInsert(List<RouteScenic> list) {
        for (RouteScenic item : list) {
            routeScenicMapper.insert(item);
        }
    }

    /**
     * 根据路线ID删除
     */
    public void deleteByRouteId(Integer routeId) {
        routeScenicMapper.deleteByRouteId(routeId);
    }
}