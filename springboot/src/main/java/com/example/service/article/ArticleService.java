package com.example.service.article;

import cn.hutool.core.date.DateUtil;
import com.example.entity.article.Article;
import com.example.mapper.article.ArticleMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 管理员业务处理
 **/
@Service
public class ArticleService {

    @Resource
    private ArticleMapper articleMapper;

    /**
     * 新增
     */
    public void add(Article article) {
        article.setCreateTime(DateUtil.now());
        article.setUpdateTime(DateUtil.now());
        article.setReadCount(0);
        article.setStatus("待审核");
        article.setRecommend("否");
        articleMapper.insert(article);
        // 插入后，article 对象应该自动获得ID
        System.out.println("插入后获取的ID: " + article.getId()); // 检查是否能获取到ID
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        articleMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(Article article) {
        article.setUpdateTime(DateUtil.now());
        articleMapper.updateById(article);
    }

    /**
     * 根据ID查询
     */
    public Article selectById(Integer id) {
        return articleMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Article> selectAll(Article article) {
        return articleMapper.selectAll(article);
    }

    /**
     * 分页查询
     */
    public PageInfo<Article> selectPage(Article article, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Article> list = articleMapper.selectAll(article);
        return PageInfo.of(list);
    }

    /**
     *
     * 增加阅读量
     */
    public void increaseReadCount(Integer id) {
        Article article = selectById(id);
        if (article != null) {
            article.setReadCount((article.getReadCount() == null ? 0 : article.getReadCount()) + 1);
            updateById(article);
        }
    }

}