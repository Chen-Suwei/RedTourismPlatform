package com.example.service.scenic;

import cn.hutool.core.date.DateUtil;
import com.example.entity.scenic.ScenicCollect;
import com.example.mapper.scenic.ScenicCollectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 管理员业务处理
 **/
@Service
public class ScenicCollectService {

    @Resource
    private ScenicCollectMapper scenicCollectMapper;

    /**
     * 新增
     */
    public void add(ScenicCollect scenicCollect) {
        scenicCollect.setTime(DateUtil.now());
        scenicCollectMapper.insert(scenicCollect);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        scenicCollectMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(ScenicCollect scenicCollect) {
        scenicCollectMapper.updateById(scenicCollect);
    }

    /**
     * 根据ID查询
     */
    public ScenicCollect selectById(Integer id) {
        return scenicCollectMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<ScenicCollect> selectAll(ScenicCollect scenicCollect) {
        return scenicCollectMapper.selectAll(scenicCollect);
    }

    /**
     * 分页查询
     */
    public PageInfo<ScenicCollect> selectPage(ScenicCollect scenicCollect, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ScenicCollect> list = scenicCollectMapper.selectAll(scenicCollect);
        return PageInfo.of(list);
    }

}