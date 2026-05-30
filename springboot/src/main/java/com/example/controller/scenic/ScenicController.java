package com.example.controller.scenic;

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
import com.example.entity.scenic.Scenic;
import com.example.service.business.AdminLogService;
import com.example.service.scenic.ScenicService;
import com.github.pagehelper.PageInfo;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 管理员前端操作接口
 **/
@RestController
@RequestMapping("/scenic")
public class ScenicController {

    @Resource
    private ScenicService scenicService;
    @Resource
    private AdminLogService adminLogService;

    /**
     * 新增（自动创建景点管理员）
     */
    @PostMapping("/add")
    public Result add(@RequestBody Scenic scenic, HttpServletRequest request) {
        scenicService.add(scenic);
        Integer scenicId = scenic.getId();
        // 记录日志
        String adminName = (String) request.getAttribute("adminName");
        Integer adminId = (Integer) request.getAttribute("adminId");
        if (adminId != null) {
            adminLogService.log(adminId, adminName, "新增景点",
                    "景点: " + scenic.getName(), "新增景点ID=" + scenicId, request);
        }
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id, HttpServletRequest request) {
        Scenic scenic = scenicService.selectById(id);
        scenicService.deleteById(id);
        String adminName = (String) request.getAttribute("adminName");
        Integer adminId = (Integer) request.getAttribute("adminId");
        if (adminId != null && scenic != null) {
            adminLogService.log(adminId, adminName, "删除景点",
                    "景点: " + scenic.getName(), "删除景点ID=" + id, request);
        }
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody Scenic scenic, HttpServletRequest request) {
        scenicService.updateById(scenic);
        String adminName = (String) request.getAttribute("adminName");
        Integer adminId = (Integer) request.getAttribute("adminId");
        if (adminId != null) {
            adminLogService.log(adminId, adminName, "修改景点",
                    "景点: " + scenic.getName(), "修改景点ID=" + scenic.getId(), request);
        }
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Scenic scenic = scenicService.selectById(id);
        return Result.success(scenic);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(Scenic scenic) {
        List<Scenic> list = scenicService.selectAll(scenic);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(Scenic scenic,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Scenic> page = scenicService.selectPage(scenic, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 增加阅读量
     */
    @PutMapping("/increaseVisitCount/{id}")
    public Result increaseReadCount(@PathVariable Integer id) {
        Scenic scenic = scenicService.selectById(id);
        if (scenic != null) {
            Integer currentCount = scenic.getVisitCount();
            scenic.setVisitCount((currentCount == null ? 0 : currentCount) + 1);
            scenicService.updateById(scenic);
        }
        return Result.success();
    }

}