package com.example.mapper.comment;

import java.util.List;

import com.example.entity.comment.GoodsComment;

/**
 * 操作商品评论相关数据接口
 */
public interface GoodsCommentMapper {

    /**
     * 新增
     */
    int insert(GoodsComment goodsComment);

    /**
     * 删除
     */
    int deleteById(Integer id);

    /**
     * 修改
     */
    int updateById(GoodsComment goodsComment);

    /**
     * 根据ID查询
     */
    GoodsComment selectById(Integer id);

    /**
     * 查询所有
     */
    List<GoodsComment> selectAll(GoodsComment goodsComment);

    /**
     * 根据商品ID查询评论
     */
    List<GoodsComment> selectByGoodsId(Integer goodsId);

    /**
     * 根据订单ID查询评论
     */
    List<GoodsComment> selectByOrderId(Integer orderId);

    /**
     * 根据用户ID和商品ID查询是否已评价
     */
    List<GoodsComment> selectByUserAndGoods(Integer userId, Integer goodsId, Integer orderId);
}
