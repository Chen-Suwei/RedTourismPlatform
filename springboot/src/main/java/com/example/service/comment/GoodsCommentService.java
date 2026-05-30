package com.example.service.comment;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.entity.comment.GoodsComment;
import com.example.mapper.comment.GoodsCommentMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import cn.hutool.core.date.DateUtil;
import jakarta.annotation.Resource;

@Service
public class GoodsCommentService {

    @Resource
    private GoodsCommentMapper goodsCommentMapper;

    /**
     * 新增
     */
    public void add(GoodsComment goodsComment) {
        goodsComment.setTime(DateUtil.now());
        goodsCommentMapper.insert(goodsComment);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        goodsCommentMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(GoodsComment goodsComment) {
        goodsCommentMapper.updateById(goodsComment);
    }

    /**
     * 根据ID查询
     */
    public GoodsComment selectById(Integer id) {
        return goodsCommentMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<GoodsComment> selectAll(GoodsComment goodsComment) {
        return goodsCommentMapper.selectAll(goodsComment);
    }

    /**
     * 分页查询
     */
    public PageInfo<GoodsComment> selectPage(GoodsComment goodsComment, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<GoodsComment> list = goodsCommentMapper.selectAll(goodsComment);
        return PageInfo.of(list);
    }

    /**
     * 根据商品ID查询评论
     */
    public List<GoodsComment> selectByGoodsId(Integer goodsId) {
        return goodsCommentMapper.selectByGoodsId(goodsId);
    }

    /**
     * 根据订单ID查询评论
     */
    public List<GoodsComment> selectByOrderId(Integer orderId) {
        return goodsCommentMapper.selectByOrderId(orderId);
    }

    /**
     * 查询用户对某商品在某订单中的评论
     */
    public List<GoodsComment> selectByUserAndGoods(Integer userId, Integer goodsId, Integer orderId) {
        return goodsCommentMapper.selectByUserAndGoods(userId, goodsId, orderId);
    }
}
