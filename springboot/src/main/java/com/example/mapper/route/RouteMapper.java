package com.example.mapper.route;

import com.example.entity.route.Route;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface RouteMapper {
    List<Route> selectAll(Route route);
    Route selectById(Integer id);
    void insert(Route route);
    void updateById(Route route);
    void deleteById(Integer id);
    void increaseVisitCount(@Param("id") Integer id);

    List<Route> selectByUser(Route route);
}