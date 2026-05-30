package com.example.controller.route;

import com.example.common.Result;
import com.example.entity.route.Route;
import com.example.entity.route.RouteScenic;
import com.example.service.route.RouteScenicService;
import com.example.service.route.RouteService;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/route")
public class RouteController {

    @Autowired
    private RouteService routeService;

    @Autowired
    private RouteScenicService routeScenicService;

    /**
     * 分页查询路线（前台）
     */
    @GetMapping("/selectPage")
    public Result selectPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            String name,           // 路线名称
            String mode,           // 行动方式
            String recommend,      // 推荐状态
            String status          // 上架状态（前台只显示'通过'）
    ) {
        // 前台只显示已通过的路线
        if (status == null) {
            status = "通过";
        }
        PageInfo<Route> pageInfo = routeService.selectPage(pageNum, pageSize, name, mode, recommend, status);
        return Result.success(pageInfo);
    }

    /**
     * 后台管理分页查询
     */
    @GetMapping("/admin/selectPage")
    public Result adminSelectPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            Route route
    ) {
        PageInfo<Route> pageInfo = routeService.adminSelectPage(pageNum, pageSize, route);
        return Result.success(pageInfo);
    }

    /**
     * 查询详情
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Route route = routeService.selectById(id);
        // 查询关联的景点
        List<RouteScenic> scenicList = routeScenicService.selectByRouteId(id);
        Map<String, Object> result = new HashMap<>();
        result.put("route", route);
        result.put("scenicList", scenicList);
        return Result.success(result);
    }

    /**
     * 新增路线
     */
    @PostMapping("/add")
    public Result add(@RequestBody Route routeDTO) {
        routeService.add(routeDTO);
        return Result.success();
    }

    /**
     * 修改路线
     */
    @PutMapping("/update")
    public Result update(@RequestBody Route routeDTO) {
        routeService.update(routeDTO);
        return Result.success();
    }

    /**
     * 删除路线
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        routeService.delete(id);
        return Result.success();
    }

    /**
     * 更新状态（审核）
     */
    @PutMapping("/updateStatus")
    public Result updateStatus(@RequestParam Integer id, @RequestParam String status) {
        routeService.updateStatus(id, status);
        return Result.success();
    }

    /**
     * 更新推荐状态
     */
    @PutMapping("/updateRecommend")
    public Result updateRecommend(@RequestParam Integer id, @RequestParam String recommend) {
        routeService.updateRecommend(id, recommend);
        return Result.success();
    }

    /**
     * 增加浏览量
     */
    @PutMapping("/increaseVisitCount/{id}")
    public Result increaseVisitCount(@PathVariable Integer id) {
        routeService.increaseVisitCount(id);
        return Result.success();
    }

    /**
     * 根据用户ID分页查询路线（我的路线）
     */
    @GetMapping("/selectByUser")
    public Result selectByUser(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Integer userId,
            String name,
            String mode,
            String status
    ) {
        PageInfo<Route> pageInfo = routeService.selectByUser(pageNum, pageSize, userId, name, mode, status);
        return Result.success(pageInfo);
    }
}