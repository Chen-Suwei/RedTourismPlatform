package com.example.service.scenic;

import com.example.entity.scenic.ScenicLocation;
import com.example.mapper.scenic.ScenicLocationMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 管理员业务处理
 **/
@Service
public class ScenicLocationService {

    @Resource
    private ScenicLocationMapper scenicLocationMapper;

    /**
     * 新增
     */
    public void add(ScenicLocation scenicLocation) { scenicLocationMapper.insert(scenicLocation); }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        scenicLocationMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(ScenicLocation scenicLocation) {
        scenicLocationMapper.updateById(scenicLocation);
    }

    /**
     * 根据ID查询
     */
    public ScenicLocation selectById(Integer id) {
        return scenicLocationMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<ScenicLocation> selectAll(ScenicLocation scenicLocation) {
        return scenicLocationMapper.selectAll(scenicLocation);
    }

    /**
     * 分页查询
     */
    public PageInfo<ScenicLocation> selectPage(ScenicLocation scenicLocation, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ScenicLocation> list = scenicLocationMapper.selectAll(scenicLocation);
        return PageInfo.of(list);
    }

}