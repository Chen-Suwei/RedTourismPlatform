package com.example.controller.business;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.common.Result;
import com.example.entity.business.AdminLog;
import com.example.service.business.AdminLogService;
import com.github.pagehelper.PageInfo;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/adminLog")
public class AdminLogController {

    @Resource
    private AdminLogService adminLogService;

    /**
     * 记录日志（内部调用）
     */
    @PostMapping("/add")
    public Result add(@RequestBody AdminLog adminLog, HttpServletRequest request) {
        adminLogService.log(adminLog.getAdminId(), adminLog.getAdminName(),
                adminLog.getAction(), adminLog.getTarget(), adminLog.getDetail(), request);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        adminLogService.deleteById(id);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        return Result.success(adminLogService.selectById(id));
    }

    @GetMapping("/selectAll")
    public Result selectAll(AdminLog adminLog) {
        List<AdminLog> list = adminLogService.selectAll(adminLog);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(AdminLog adminLog,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<AdminLog> page = adminLogService.selectPage(adminLog, pageNum, pageSize);
        return Result.success(page);
    }
}
