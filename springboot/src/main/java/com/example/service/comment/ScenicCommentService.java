package com.example.service.comment;

import cn.hutool.core.date.DateUtil;
import com.example.entity.comment.ScenicComment;
import com.example.mapper.comment.ScenicCommentMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 管理员业务处理
 **/
@Service
public class ScenicCommentService {

    @Resource
    private ScenicCommentMapper scenicCommentMapper;

    /**
     * 新增
     */
    public void add(ScenicComment scenicComment) {
        scenicComment.setTime(DateUtil.now());
        scenicCommentMapper.insert(scenicComment);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        scenicCommentMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(ScenicComment scenicComment) {
        scenicCommentMapper.updateById(scenicComment);
    }

    /**
     * 根据ID查询
     */
    public ScenicComment selectById(Integer id) {
        return scenicCommentMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<ScenicComment> selectAll(ScenicComment scenicComment) {
        return scenicCommentMapper.selectAll(scenicComment);
    }

    /**
     * 分页查询
     */
    public PageInfo<ScenicComment> selectPage(ScenicComment scenicComment, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ScenicComment> list = scenicCommentMapper.selectAll(scenicComment);
        return PageInfo.of(list);
    }

}