package com.example.service.scenic;

import com.example.entity.scenic.Theme;
import com.example.mapper.scenic.ThemeMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 管理员业务处理
 **/
@Service
public class ThemeService {

    @Resource
    private ThemeMapper themeMapper;

    /**
     * 新增
     */
    public void add(Theme theme) {
        themeMapper.insert(theme);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        themeMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(Theme theme) {
        themeMapper.updateById(theme);
    }

    /**
     * 根据ID查询
     */
    public Theme selectById(Integer id) {
        return themeMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Theme> selectAll(Theme theme) {
        return themeMapper.selectAll(theme);
    }

    /**
     * 分页查询
     */
    public PageInfo<Theme> selectPage(Theme theme, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Theme> list = themeMapper.selectAll(theme);
        return PageInfo.of(list);
    }

}