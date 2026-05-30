package com.example.controller.business;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
import com.example.entity.business.GoodsOrderDetail;
import com.example.entity.business.Orders;
import com.example.entity.business.TicketOrderDetail;
import com.example.mapper.business.GoodsOrderDetailMapper;
import com.example.mapper.business.TicketOrderDetailMapper;
import com.example.service.business.OrdersService;
import com.github.pagehelper.PageInfo;

import jakarta.annotation.Resource;

@RestController
@RequestMapping("/orders")
public class OrdersController {

    @Resource
    private OrdersService ordersService;
    @Resource
    private GoodsOrderDetailMapper goodsOrderDetailMapper;
    @Resource
    private TicketOrderDetailMapper ticketOrderDetailMapper;

    @PostMapping("/add")
    public Result add(@RequestBody Orders orders) {
        ordersService.add(orders);
        return Result.success();
    }

    @PostMapping("/createGoodsOrder")
    public Result createGoodsOrder(@RequestBody Map<String, Object> params) {
        Integer userId = (Integer) params.get("userId");
        @SuppressWarnings("unchecked")
        List<Integer> cartIds = (List<Integer>) params.get("cartIds");
        // 配送地址信息
        String deliveryName = (String) params.get("deliveryName");
        String deliveryPhone = (String) params.get("deliveryPhone");
        String deliveryAddress = (String) params.get("deliveryAddress");
        Orders orders = ordersService.createGoodsOrder(userId, cartIds, deliveryName, deliveryPhone, deliveryAddress);
        return Result.success(orders);
    }


    @PostMapping("/createTicketOrder")
    public Result createTicketOrder(@RequestBody Map<String, Object> params) {
        Integer userId = (Integer) params.get("userId");
        Integer ticketId = (Integer) params.get("ticketId");
        Integer num = (Integer) params.get("num");
        String ticketName = (String) params.get("ticketName");
        BigDecimal ticketPrice = new BigDecimal(params.get("ticketPrice").toString());
        Integer scenicId = (Integer) params.get("scenicId");
        String scenicName = (String) params.get("scenicName");
        String scenicCover = (String) params.get("scenicCover");
        String visitDate = (String) params.get("visitDate");

        Orders orders = ordersService.createTicketOrder(
                userId, ticketId, num, ticketName, ticketPrice,
                scenicId, scenicName, scenicCover, visitDate
        );
        return Result.success(orders);
    }

    /**
     * 模拟支付（请求体携带当前用户ID 和 支付方式）
     */
    @PutMapping("/pay/{id}")
    public Result pay(@PathVariable Integer id, @RequestBody Map<String, Object> params) {
        // 防止前端传空字符串或 "null"
        if (id == null) {
            return Result.error("订单ID不能为空");
        }
        Integer userId = null;
        Object userIdObj = params.get("userId");
        if (userIdObj instanceof Integer intUserId) {
            userId = intUserId;
        } else if (userIdObj instanceof String strUserId) {
            try {
                userId = Integer.parseInt(strUserId);
            } catch (NumberFormatException e) {
                return Result.error("用户ID格式错误");
            }
        }
        if (userId == null) {
            return Result.error("用户ID不能为空");
        }
        ordersService.mockPay(id, userId);
        return Result.success();
    }

    /**
     * 取消订单（逻辑取消）
     */
    @PutMapping("/cancel/{id}")
    public Result cancel(@PathVariable Integer id, @RequestBody Map<String, Object> params) {
        Integer userId = (Integer) params.get("userId");
        ordersService.cancelOrder(id, userId);
        return Result.success();
    }

    @GetMapping("/detail/{id}")
    public Result getOrderDetail(@PathVariable Integer id) {
        if (id == null) {
            return Result.error("订单ID不能为空");
        }
        Orders orders = ordersService.selectById(id);
        if (orders == null) {
            return Result.error("订单不存在");
        }
        // 查询商品明细
        List<GoodsOrderDetail> goodsDetails = goodsOrderDetailMapper.selectByOrderId(id);
        // 查询门票明细
        List<TicketOrderDetail> ticketDetails = ticketOrderDetailMapper.selectByOrderId(id);

        Map<String, Object> result = new HashMap<>();
        result.put("order", orders);
        result.put("goodsDetails", goodsDetails);
        result.put("ticketDetails", ticketDetails);
        return Result.success(result);
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        ordersService.deleteById(id);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody Orders orders) {
        ordersService.updateById(orders);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Orders orders = ordersService.selectById(id);
        return Result.success(orders);
    }

    @GetMapping("/selectByUserId/{userId}")
    public Result selectByUserId(@PathVariable Integer userId,
                                  @RequestParam(required = false) String status,
                                  @RequestParam(required = false) String startTime,
                                  @RequestParam(required = false) String endTime) {
        Orders orders = new Orders();
        orders.setUserId(userId);
        orders.setStatus(status);
        orders.setStartTime(startTime);
        orders.setEndTime(endTime);
        List<Orders> list = ordersService.selectByUserId(orders);
        return Result.success(list);
    }

    @GetMapping("/selectAll")
    public Result selectAll(Orders orders) {
        List<Orders> list = ordersService.selectAll(orders);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(Orders orders,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Orders> page = ordersService.selectPage(orders, pageNum, pageSize);
        return Result.success(page);
    }

    // ====== 配送管理接口 ======

    /**
     * 发货（管理员操作）
     */
    @PutMapping("/deliver/{id}")
    public Result deliver(@PathVariable Integer id, @RequestBody Map<String, Object> params) {
        Integer userId = (Integer) params.get("userId");
        ordersService.deliverOrder(id, userId);
        return Result.success();
    }

    /**
     * 签收（用户确认收货）
     */
    @PutMapping("/sign/{id}")
    public Result sign(@PathVariable Integer id, @RequestBody Map<String, Object> params) {
        Integer userId = (Integer) params.get("userId");
        ordersService.signOrder(id, userId);
        return Result.success();
    }
}