package com.example.controller.business;

import com.example.common.Result;
import com.example.entity.business.TransactionFlow;
import com.example.service.business.TransactionFlowService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/transactionFlow")
public class TransactionFlowController {
    @Resource private TransactionFlowService transactionFlowService;

    @PostMapping("/add") public Result add(@RequestBody TransactionFlow flow) { transactionFlowService.add(flow); return Result.success(); }
    @DeleteMapping("/delete/{id}") public Result deleteById(@PathVariable Integer id) { transactionFlowService.deleteById(id); return Result.success(); }
    @GetMapping("/selectById/{id}") public Result selectById(@PathVariable Integer id) { return Result.success(transactionFlowService.selectById(id)); }
    @GetMapping("/selectAll") public Result selectAll(TransactionFlow flow) { return Result.success(transactionFlowService.selectAll(flow)); }
    @GetMapping("/selectPage") public Result selectPage(TransactionFlow flow,
        @RequestParam(defaultValue = "1") Integer pageNum, @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(transactionFlowService.selectPage(flow, pageNum, pageSize));
    }
}
