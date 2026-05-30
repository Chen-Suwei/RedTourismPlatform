package com.example.entity.business;

import java.math.BigDecimal;

/**
 * 商品订单详情实体，对应 goods_order_detail 表
 */
public class GoodsOrderDetail {

    /** 主键ID */
    private Integer id;
    /** 商品ID */
    private Integer goodsId;
    /** 商品数量 */
    private Integer num;
    /** 订单ID */
    private Integer orderId;
    /** 商品图片（快照） */
    private String goodsImg;
    /** 商品名称（快照） */
    private String goodsName;
    /**单价 */
    private BigDecimal price;
    /**小计 */
    private BigDecimal subtotal;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getGoodsId() {
        return goodsId;
    }

    public void setGoodsId(Integer goodsId) {
        this.goodsId = goodsId;
    }

    public Integer getNum() {
        return num;
    }

    public void setNum(Integer num) {
        this.num = num;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public String getGoodsImg() {
        return goodsImg;
    }

    public void setGoodsImg(String goodsImg) {
        this.goodsImg = goodsImg;
    }

    public String getGoodsName() {
        return goodsName;
    }

    public void setGoodsName(String goodsName) {
        this.goodsName = goodsName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}