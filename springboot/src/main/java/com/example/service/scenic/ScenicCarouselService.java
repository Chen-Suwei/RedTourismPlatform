package com.example.service.scenic;

import com.example.entity.scenic.ScenicCarousel;
import com.example.mapper.scenic.ScenicCarouselMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 管理员业务处理
 **/
@Service
public class ScenicCarouselService {

    @Resource
    private ScenicCarouselMapper scenicCarouselMapper;

    /**
     * 新增
     */
    public void add(ScenicCarousel scenicCarousel) {
        scenicCarouselMapper.insert(scenicCarousel);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        scenicCarouselMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(ScenicCarousel scenicCarousel) {
        scenicCarouselMapper.updateById(scenicCarousel);
    }

    /**
     * 根据ID查询
     */
    public ScenicCarousel selectById(Integer id) {
        return scenicCarouselMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<ScenicCarousel> selectAll(ScenicCarousel scenicCarousel) {
        return scenicCarouselMapper.selectAll(scenicCarousel);
    }

    /**
     * 分页查询
     */
    public PageInfo<ScenicCarousel> selectPage(ScenicCarousel scenicCarousel, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ScenicCarousel> list = scenicCarouselMapper.selectAll(scenicCarousel);
        return PageInfo.of(list);
    }

}