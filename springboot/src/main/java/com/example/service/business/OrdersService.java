package com.example.service.business;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.entity.Cart;
import com.example.entity.business.GoodsOrderDetail;
import com.example.entity.business.Orders;
import com.example.entity.business.TicketOrderDetail;
import com.example.entity.goods.Goods;
import com.example.entity.ticket.TicketCalendar;
import com.example.entity.user.User;
import com.example.exception.BusinessException;
import com.example.mapper.CartMapper;
import com.example.mapper.business.GoodsOrderDetailMapper;
import com.example.mapper.business.OrdersMapper;
import com.example.mapper.business.TicketOrderDetailMapper;
import com.example.mapper.goods.GoodsMapper;
import com.example.mapper.ticket.TicketCalendarMapper;
import com.example.mapper.ticket.TicketMapper;
import com.example.mapper.user.UserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import jakarta.annotation.Resource;

@Service
public class OrdersService {

    @Resource
    private OrdersMapper ordersMapper;
    @Resource
    private CartMapper cartMapper;
    @Resource
    private GoodsOrderDetailMapper goodsOrderDetailMapper;
    @Resource
    private TicketOrderDetailMapper ticketOrderDetailMapper;
    @Resource
    private TicketCalendarMapper ticketCalendarMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private GoodsMapper goodsMapper;
    @Resource
    private TicketMapper ticketMapper;

    private final cn.hutool.core.lang.Snowflake snowflake = IdUtil.getSnowflake(1, 1);

    @Resource
    private com.example.mapper.user.UserLocationMapper userLocationMapper;
    @Resource
    private com.example.mapper.user.AdminMapper adminMapper;
    @Resource
    private com.example.mapper.business.TransactionFlowMapper transactionFlowMapper;

    private String generateOrderNo() {
        return DateUtil.format(new Date(), "yyyyMMdd") + snowflake.nextIdStr();
    }

    /**
     * 从购物车生成商品订单（增加单价快照）
     */
    @Transactional
    public Orders createGoodsOrder(Integer userId, List<Integer> cartIds,
                                    String deliveryName, String deliveryPhone, String deliveryAddress) {
        BigDecimal total = BigDecimal.ZERO;
        // 第一轮：校验所有购物车项，计算总额
        for (Integer cartId : cartIds) {
            Cart cart = cartMapper.selectById(cartId);
            if (cart == null || cart.getGoodsId() == null) {
                throw new RuntimeException("购物车数据异常");
            }
            Goods goods = goodsMapper.selectById(cart.getGoodsId());
            if (goods == null || !"上架".equals(goods.getStatus())) {
                throw new RuntimeException("商品不可购买");
            }
            if (goods.getStore() < cart.getNum()) {
                throw new RuntimeException("商品【" + goods.getName() + "】库存不足");
            }
            total = total.add(goods.getPrice().multiply(BigDecimal.valueOf(cart.getNum())));
        }

        // 创建订单
        Orders orders = new Orders();
        orders.setUserId(userId);
        orders.setTotal(total);
        orders.setStatus("待支付");
        orders.setTime(DateUtil.now());
        orders.setOrderNo(generateOrderNo());
        // 保存配送地址（仅商品订单需要）
        if (deliveryName != null) orders.setDeliveryName(deliveryName);
        if (deliveryPhone != null) orders.setDeliveryPhone(deliveryPhone);
        if (deliveryAddress != null) orders.setDeliveryAddress(deliveryAddress);
        orders.setDeliveryStatus("待发货");
        ordersMapper.insert(orders);
        Integer orderId = orders.getId();

        // 第二轮：生成订单详情（使用 Goods 表的实时数据），并删除购物车
        for (Integer cartId : cartIds) {
            Cart cart = cartMapper.selectById(cartId);
            Goods goods = goodsMapper.selectById(cart.getGoodsId());

            GoodsOrderDetail detail = new GoodsOrderDetail();
            detail.setOrderId(orderId);
            detail.setGoodsId(goods.getId());
            detail.setNum(cart.getNum());
            detail.setGoodsName(goods.getName());   // 从商品表获取
            detail.setGoodsImg(goods.getImg());     // 从商品表获取
            detail.setPrice(goods.getPrice());
            detail.setSubtotal(goods.getPrice().multiply(BigDecimal.valueOf(cart.getNum())));
            goodsOrderDetailMapper.insert(detail);

            // 删除已结算的购物车项
            cartMapper.deleteById(cartId);  // 注意：cartId 是 Cart 的主键
        }

        return orders;
    }


    /**
     * 创建门票订单（根据 ticketId 和 visitDate 确定日历）
     */
    @Transactional
    public Orders createTicketOrder(Integer userId, Integer ticketId, Integer num,
                                    String ticketName, BigDecimal ticketPrice,
                                    Integer scenicId, String scenicName, String scenicCover,
                                    String visitDate) {
        // 查询日历记录
        TicketCalendar calendar = ticketCalendarMapper.selectByTicketIdAndDate(ticketId, visitDate);
        if (calendar == null || !"上架".equals(calendar.getStatus())) {
            throw new BusinessException("该日期门票不可购买");
        }
        if (calendar.getAvailableCount() < num) {
            throw new BusinessException("该日期门票库存不足");
        }

        // 使用日历价格（如果日历价格不为空则覆盖）
        BigDecimal unitPrice = calendar.getPrice() != null ? calendar.getPrice() : ticketPrice;
        BigDecimal total = unitPrice.multiply(BigDecimal.valueOf(num));

        // 创建订单
        Orders orders = new Orders();
        orders.setUserId(userId);
        orders.setTotal(total);
        orders.setStatus("待支付");
        orders.setTime(DateUtil.now());
        orders.setOrderNo(generateOrderNo());
        ordersMapper.insert(orders);
        Integer orderId = orders.getId();

        // 创建门票订单详情
        TicketOrderDetail detail = new TicketOrderDetail();
        detail.setOrderId(orderId);
        detail.setTicketId(ticketId);
        detail.setNum(num);
        detail.setScenicId(scenicId);
        detail.setScenicName(scenicName);
        detail.setScenicCover(scenicCover);
        detail.setTicketType(ticketName);
        detail.setVisitDate(calendar.getDate());
        detail.setCalendarId(calendar.getId());
        ticketOrderDetailMapper.insert(detail);

        return orders;
    }

    /**
     * 支付：扣减门票日历库存
     */
    private void deductTicketStock(Integer orderId) {
        List<TicketOrderDetail> ticketDetails = ticketOrderDetailMapper.selectByOrderId(orderId);
        if (ticketDetails != null && !ticketDetails.isEmpty()) {
            for (TicketOrderDetail detail : ticketDetails) {
                // 乐观锁循环重试（简单实现直接重试）
                boolean success = false;
                int retries = 3;
                while (!success && retries > 0) {
                    TicketCalendar cal = ticketCalendarMapper.selectById(detail.getCalendarId());
                    if (cal == null || cal.getAvailableCount() < detail.getNum()) {
                        throw new BusinessException("门票【" + detail.getTicketType() + "】已售罄或库存不足");
                    }
                    int oldAvailable = cal.getAvailableCount();
                    int affected = ticketCalendarMapper.decreaseAvailableCount(
                            detail.getCalendarId(), detail.getNum(), oldAvailable);
                    if (affected > 0) {
                        success = true;
                    } else {
                        retries--;
                    }
                }
                if (!success) {
                    throw new BusinessException("门票库存扣减失败，请重试");
                }
            }
        }
    }

    /**
     * 模拟支付（扣除余额、扣减商品库存、扣减门票日历库存）
     */
    @Transactional
    public void mockPay(Integer orderId, Integer userId) {
        Orders orders = ordersMapper.selectById(orderId);
        if (orders == null) throw new BusinessException("订单不存在");
        if (!orders.getUserId().equals(userId)) throw new BusinessException("无权操作该订单");
        if (!"待支付".equals(orders.getStatus())) throw new BusinessException("订单状态不允许支付");

        // 1. 扣除余额
        User user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException("用户不存在");
        if (user.getAccount().compareTo(orders.getTotal()) < 0) {
            throw new BusinessException("余额不足，请充值");
        }
        user.setAccount(user.getAccount().subtract(orders.getTotal()));
        userMapper.updateById(user);

        // 2. 扣减商品库存
        List<GoodsOrderDetail> goodsDetails = goodsOrderDetailMapper.selectByOrderId(orderId);
        if (!goodsDetails.isEmpty()) {
            for (GoodsOrderDetail detail : goodsDetails) {
                int affected = goodsMapper.decreaseStore(detail.getGoodsId(), detail.getNum());
                if (affected == 0) {
                    throw new BusinessException("商品【" + detail.getGoodsName() + "】库存不足，支付失败");
                }
                goodsMapper.increaseSaleCount(detail.getGoodsId(), detail.getNum());
            }
        }

        // 3. 扣减门票日历库存（如果订单包含门票）
        List<TicketOrderDetail> ticketDetails = ticketOrderDetailMapper.selectByOrderId(orderId);
        if (ticketDetails != null && !ticketDetails.isEmpty()) {
            for (TicketOrderDetail detail : ticketDetails) {
                // 乐观锁循环重试（最多尝试3次）
                boolean success = false;
                int retries = 3;
                while (!success && retries > 0) {
                    TicketCalendar cal = ticketCalendarMapper.selectById(detail.getCalendarId());
                    if (cal == null) {
                        throw new BusinessException("门票日历数据异常");
                    }
                    if (cal.getAvailableCount() < detail.getNum()) {
                        throw new BusinessException("门票【" + detail.getTicketType() + "】已售罄");
                    }
                    int oldAvailable = cal.getAvailableCount();
                    int affected = ticketCalendarMapper.decreaseAvailableCount(
                            detail.getCalendarId(), detail.getNum(), oldAvailable);
                    if (affected > 0) {
                        success = true;
                    } else {
                        retries--;
                        if (retries == 0) {
                            throw new BusinessException("门票库存扣减失败，请重试");
                        }
                    }
                }
            }
        }

        // 4. 为关联管理员增加余额（商品按景点归属、门票按景点归属）
        java.util.Map<Integer, java.math.BigDecimal> adminSettleMap = new java.util.HashMap<>();
        // 商品订单 - 按商品的scenic_id找到管理员
        if (goodsDetails != null) {
            for (GoodsOrderDetail detail : goodsDetails) {
                Goods goods = goodsMapper.selectById(detail.getGoodsId());
                if (goods != null && goods.getScenicId() != null) {
                    // 查找管理该景区的管理员
                    List<com.example.entity.user.Admin> admins = adminMapper.selectByScenicId(goods.getScenicId());
                    for (com.example.entity.user.Admin admin : admins) {
                        java.math.BigDecimal share = detail.getSubtotal() != null ? detail.getSubtotal() : java.math.BigDecimal.ZERO;
                        adminSettleMap.merge(admin.getId(), share, java.math.BigDecimal::add);
                    }
                }
            }
        }
        // 门票订单 - 按门票的scenic_id找到管理员
        if (ticketDetails != null) {
            for (TicketOrderDetail detail : ticketDetails) {
                if (detail.getScenicId() != null) {
                    List<com.example.entity.user.Admin> admins = adminMapper.selectByScenicId(detail.getScenicId());
                    for (com.example.entity.user.Admin admin : admins) {
                        java.math.BigDecimal share = java.math.BigDecimal.valueOf(detail.getNum()).multiply(
                            java.math.BigDecimal.ZERO); // 门票收入按单价计算
                        // 简化处理：门票按总价比例粗略分配
                        adminSettleMap.merge(admin.getId(), orders.getTotal(), java.math.BigDecimal::add);
                    }
                }
            }
        }
        // 执行管理员余额增加
        for (java.util.Map.Entry<Integer, java.math.BigDecimal> entry : adminSettleMap.entrySet()) {
            com.example.entity.user.Admin admin = adminMapper.selectById(entry.getKey());
            if (admin != null) {
                java.math.BigDecimal oldAccount = admin.getAccount() != null ? admin.getAccount() : java.math.BigDecimal.ZERO;
                admin.setAccount(oldAccount.add(entry.getValue()));
                adminMapper.updateById(admin);
                // 记录结算流水
                com.example.entity.business.TransactionFlow flow = new com.example.entity.business.TransactionFlow();
                flow.setType("settle");
                flow.setAdminId(admin.getId());
                flow.setAdminName(admin.getName());
                flow.setOrderId(orderId);
                flow.setOrderNo(orders.getOrderNo());
                flow.setAmount(entry.getValue());
                flow.setBalanceBefore(oldAccount);
                flow.setBalanceAfter(admin.getAccount());
                flow.setRemark("订单结算-" + (orders.getDeliveryName() != null ? "商品" : "门票"));
                flow.setCreateTime(DateUtil.now());
                transactionFlowMapper.insert(flow);
            }
        }

        // 5. 记录用户支付流水
        com.example.entity.business.TransactionFlow payFlow = new com.example.entity.business.TransactionFlow();
        payFlow.setType("payment");
        payFlow.setUserId(userId);
        payFlow.setUserName(user.getName());
        payFlow.setOrderId(orderId);
        payFlow.setOrderNo(orders.getOrderNo());
        payFlow.setAmount(orders.getTotal());
        payFlow.setStatus("成功");
        payFlow.setRemark("用户支付-" + (orders.getDeliveryName() != null ? "商品订单" : "门票订单"));
        payFlow.setCreateTime(DateUtil.now());
        transactionFlowMapper.insert(payFlow);

        // 6. 更新订单状态
        orders.setStatus("已支付");
        orders.setTime(DateUtil.now());
        ordersMapper.updateById(orders);
    }

    /**
     * 取消订单（逻辑取消）
     */
    @Transactional
    public void cancelOrder(Integer orderId, Integer userId) {
        Orders orders = ordersMapper.selectById(orderId);
        if (orders == null) throw new BusinessException("订单不存在");
        if (!orders.getUserId().equals(userId)) throw new BusinessException("无权操作该订单");
        if (!"待支付".equals(orders.getStatus())) throw new BusinessException("仅可取消待支付订单");

        orders.setStatus("已取消");
        orders.setTime(DateUtil.now());
        ordersMapper.updateById(orders);
    }

    // ====== 配送管理 ======

    /**
     * 发货
     */
    @Transactional
    public void deliverOrder(Integer orderId, Integer userId) {
        Orders orders = ordersMapper.selectById(orderId);
        if (orders == null) throw new BusinessException("订单不存在");
        if (!"已支付".equals(orders.getStatus())) throw new BusinessException("仅已支付的订单可以发货");
        if (!"待发货".equals(orders.getDeliveryStatus())) throw new BusinessException("订单已发货或已签收");

        orders.setDeliveryStatus("已发货");
        orders.setDeliveryTime(DateUtil.now());
        ordersMapper.updateById(orders);
    }

    /**
     * 签收
     */
    @Transactional
    public void signOrder(Integer orderId, Integer userId) {
        Orders orders = ordersMapper.selectById(orderId);
        if (orders == null) throw new BusinessException("订单不存在");
        if (!orders.getUserId().equals(userId)) throw new BusinessException("无权操作该订单");
        if (!"已支付".equals(orders.getStatus())) throw new BusinessException("订单未支付");
        if (!"已发货".equals(orders.getDeliveryStatus())) throw new BusinessException("订单尚未发货");

        orders.setDeliveryStatus("已签收");
        orders.setSignTime(DateUtil.now());
        orders.setStatus("已完成");
        ordersMapper.updateById(orders);
    }

    // ====== 以下为原有方法（保持不变）======

    public void add(Orders orders) {
        orders.setStatus("待支付");
        orders.setTime(DateUtil.now());
        orders.setOrderNo(generateOrderNo());
        ordersMapper.insert(orders);
    }

    public void deleteById(Integer id) {
        ordersMapper.deleteById(id);
    }

    public void updateById(Orders orders) {
        ordersMapper.updateById(orders);
    }

    public Orders selectById(Integer id) {
        return ordersMapper.selectById(id);
    }

    public List<Orders> selectByUserId(Orders orders) {
        return ordersMapper.selectByUserId(orders);
    }

    public List<Orders> selectAll(Orders orders) {
        return ordersMapper.selectAll(orders);
    }

    public PageInfo<Orders> selectPage(Orders orders, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Orders> list = ordersMapper.selectAll(orders);
        return PageInfo.of(list);
    }
}