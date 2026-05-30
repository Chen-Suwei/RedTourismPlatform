package com.example.controller;

import com.example.common.Result;
import com.example.utils.AmapUtils;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/amap")
public class AmapController {

    @Resource
    private AmapUtils amapUtils;

    /**
     * 逆地理编码：根据坐标获取地址
     */
    @GetMapping("/regeo")
    public Result regeo(@RequestParam String location) {
        try {
            String address = amapUtils.getAddressByLocation(location);
            return Result.success(address);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取地址失败：" + e.getMessage());
        }
    }
}