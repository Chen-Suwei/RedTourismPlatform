package com.example.controller.user;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.common.Result;
import com.example.entity.user.UserLocation;
import com.example.service.user.UserLocationService;
import com.github.pagehelper.PageInfo;

import jakarta.annotation.Resource;

@RestController
@RequestMapping("/userLocation")
public class UserLocationController {

    @Resource
    private UserLocationService userLocationService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody UserLocation userLocation) {
        userLocationService.add(userLocation);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        userLocationService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody UserLocation userLocation) {
        userLocationService.updateById(userLocation);
        return Result.success();
    }

    /**
     * 设为默认地址
     */
    @PutMapping("/setDefault")
    public Result setDefault(@RequestBody UserLocation userLocation) {
        userLocationService.setDefault(userLocation.getId(), userLocation.getUserId());
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        UserLocation userLocation = userLocationService.selectById(id);
        return Result.success(userLocation);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(UserLocation userLocation) {
        List<UserLocation> list = userLocationService.selectAll(userLocation);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(UserLocation userLocation,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<UserLocation> page = userLocationService.selectPage(userLocation, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 根据用户ID查询地址列表
     */
    @GetMapping("/selectByUserId/{userId}")
    public Result selectByUserId(@PathVariable Integer userId) {
        List<UserLocation> list = userLocationService.selectByUserId(userId);
        return Result.success(list);
    }
}
