package com.example.service.goods;

import com.example.entity.goods.GoodsCarousel;
import com.example.mapper.goods.GoodsCarouselMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 管理员业务处理
 **/
@Service
public class GoodsCarouselService {

    @Resource
    private GoodsCarouselMapper goodsCarouselMapper;

    /**
     * 新增
     */
    public void add(GoodsCarousel goodsCarousel) {
        goodsCarouselMapper.insert(goodsCarousel);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        goodsCarouselMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(GoodsCarousel goodsCarousel) {
        goodsCarouselMapper.updateById(goodsCarousel);
    }

    /**
     * 根据ID查询
     */
    public GoodsCarousel selectById(Integer id) {
        return goodsCarouselMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<GoodsCarousel> selectAll(GoodsCarousel goodsCarousel) {
        return goodsCarouselMapper.selectAll(goodsCarousel);
    }

    /**
     * 分页查询
     */
    public PageInfo<GoodsCarousel> selectPage(GoodsCarousel goodsCarousel, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<GoodsCarousel> list = goodsCarouselMapper.selectAll(goodsCarousel);
        return PageInfo.of(list);
    }

}