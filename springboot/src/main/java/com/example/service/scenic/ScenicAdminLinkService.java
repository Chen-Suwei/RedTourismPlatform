package com.example.service.scenic;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.entity.scenic.ScenicAdminLink;
import com.example.mapper.scenic.ScenicAdminLinkMapper;

import cn.hutool.core.date.DateUtil;
import jakarta.annotation.Resource;

@Service
public class ScenicAdminLinkService {

    @Resource
    private ScenicAdminLinkMapper scenicAdminLinkMapper;

    public void add(ScenicAdminLink link) {
        link.setCreateTime(DateUtil.now());
        scenicAdminLinkMapper.insert(link);
    }

    public void deleteById(Integer id) {
        scenicAdminLinkMapper.deleteById(id);
    }

    public void deleteByScenicId(Integer scenicId) {
        scenicAdminLinkMapper.deleteByScenicId(scenicId);
    }

    public List<ScenicAdminLink> selectAll(ScenicAdminLink link) {
        return scenicAdminLinkMapper.selectAll(link);
    }

    public List<ScenicAdminLink> selectByScenicId(Integer scenicId) {
        return scenicAdminLinkMapper.selectByScenicId(scenicId);
    }

    public ScenicAdminLink selectByAdminId(Integer adminId) {
        return scenicAdminLinkMapper.selectByAdminId(adminId);
    }
}
