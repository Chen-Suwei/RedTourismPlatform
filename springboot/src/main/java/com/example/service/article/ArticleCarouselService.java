package com.example.service.article;

import com.example.entity.article.ArticleCarousel;
import com.example.mapper.article.ArticleCarouselMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 管理员业务处理
 **/
@Service
public class ArticleCarouselService {

    @Resource
    private ArticleCarouselMapper articleCarouselMapper;

    /**
     * 新增
     */
    public void add(ArticleCarousel articleCarousel) {
        articleCarouselMapper.insert(articleCarousel);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        articleCarouselMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(ArticleCarousel articleCarousel) {
        articleCarouselMapper.updateById(articleCarousel);
    }

    /**
     * 根据ID查询
     */
    public ArticleCarousel selectById(Integer id) {
        return articleCarouselMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<ArticleCarousel> selectAll(ArticleCarousel articleCarousel) {
        return articleCarouselMapper.selectAll(articleCarousel);
    }

    /**
     * 分页查询
     */
    public PageInfo<ArticleCarousel> selectPage(ArticleCarousel articleCarousel, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ArticleCarousel> list = articleCarouselMapper.selectAll(articleCarousel);
        return PageInfo.of(list);
    }

}