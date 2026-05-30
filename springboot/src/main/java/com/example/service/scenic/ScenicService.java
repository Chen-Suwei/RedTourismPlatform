package com.example.service.scenic;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.entity.scenic.Scenic;
import com.example.entity.scenic.ScenicAdminLink;
import com.example.entity.user.Admin;
import com.example.mapper.scenic.ScenicAdminLinkMapper;
import com.example.mapper.scenic.ScenicMapper;
import com.example.mapper.user.AdminMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import cn.hutool.core.date.DateUtil;
import jakarta.annotation.Resource;

/**
 * 管理员业务处理
 **/
@Service
public class ScenicService {

    @Resource
    private ScenicMapper scenicMapper;
    @Resource
    private AdminMapper adminMapper;
    @Resource
    private ScenicAdminLinkMapper scenicAdminLinkMapper;

    /**
     * 新增景点 - 自动创建关联景点管理员账号
     */
    @Transactional
    public void add(Scenic scenic) {
        scenic.setVisitCount(0);
        scenicMapper.insert(scenic);
        Integer scenicId = scenic.getId();

        // 自动创建该景点的管理员
        Admin admin = new Admin();
        String adminUsername = "scenic_" + scenicId;
        admin.setUsername(adminUsername);
        admin.setPassword("admin123");
        admin.setName(scenic.getName() + "-管理员");
        admin.setRole("管理员");
        admin.setRoleType("scenic_admin");
        admin.setScenicId(scenicId);
        adminMapper.insert(admin);

        // 建立关联
        ScenicAdminLink link = new ScenicAdminLink();
        link.setScenicId(scenicId);
        link.setAdminId(admin.getId());
        link.setCreateTime(DateUtil.now());
        scenicAdminLinkMapper.insert(link);
    }

    /**
     * 删除景点（同时清理关联管理员和关联关系）
     */
    @Transactional
    public void deleteById(Integer id) {
        // 查找关联的管理员
        List<ScenicAdminLink> links = scenicAdminLinkMapper.selectByScenicId(id);
        if (links != null) {
            for (ScenicAdminLink link : links) {
                adminMapper.deleteById(link.getAdminId());
            }
        }
        scenicAdminLinkMapper.deleteByScenicId(id);
        scenicMapper.deleteById(id);
    }

    /**
     * 修改
     */
    public void updateById(Scenic scenic) {
        scenicMapper.updateById(scenic);
    }

    /**
     * 根据ID查询
     */
    public Scenic selectById(Integer id) {
        return scenicMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Scenic> selectAll(Scenic scenic) {
        return scenicMapper.selectAll(scenic);
    }

    /**
     * 分页查询
     */
    public PageInfo<Scenic> selectPage(Scenic scenic, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize).setCount(false);
        List<Scenic> list = scenicMapper.selectAll(scenic);
        // 手动计算总数
        long total = scenicMapper.countAll(scenic);
        PageInfo<Scenic> pageInfo = PageInfo.of(list);
        pageInfo.setTotal(total);
        return pageInfo;
    }

    /**
     *
     * 增加阅读量
     */
    public void increaseVisitCount(Integer id) {
        Scenic scenic = selectById(id);
        if (scenic != null) {
            Integer currentCount = scenic.getVisitCount();
            scenic.setVisitCount((currentCount == null ? 0 : currentCount) + 1);
            updateById(scenic);
        }
    }

}