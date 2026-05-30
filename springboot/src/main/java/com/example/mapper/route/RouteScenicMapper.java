package com.example.mapper.route;

import com.example.entity.route.RouteScenic;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface RouteScenicMapper {
    List<RouteScenic> selectByRouteIdWithScenic(@Param("routeId") Integer routeId);
    void insert(RouteScenic routeScenic);
    void deleteByRouteId(@Param("routeId") Integer routeId);
}