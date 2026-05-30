package com.example.service.goods;

import cn.hutool.core.date.DateUtil;
import com.example.entity.goods.GoodsCollect;
import com.example.mapper.goods.GoodsCollectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 管理员业务处理
 **/
@Service
public class GoodsCollectService {

    @Resource
    private GoodsCollectMapper goodsCollectMapper;

    /**
     * 新增
     */
    public void add(GoodsCollect goodsCollect) {
        goodsCollect.setTime(DateUtil.now());
        goodsCollectMapper.insert(goodsCollect);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        goodsCollectMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(GoodsCollect goodsCollect) {
        goodsCollectMapper.updateById(goodsCollect);
    }

    /**
     * 根据ID查询
     */
    public GoodsCollect selectById(Integer id) {
        return goodsCollectMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<GoodsCollect> selectAll(GoodsCollect goodsCollect) {
        return goodsCollectMapper.selectAll(goodsCollect);
    }

    /**
     * 分页查询
     */
    public PageInfo<GoodsCollect> selectPage(GoodsCollect goodsCollect, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<GoodsCollect> list = goodsCollectMapper.selectAll(goodsCollect);
        return PageInfo.of(list);
    }

}