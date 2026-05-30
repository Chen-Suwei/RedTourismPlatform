package com.example.mapper.scenic;

import java.util.List;

import com.example.entity.scenic.ScenicAdminLink;

public interface ScenicAdminLinkMapper {

    int insert(ScenicAdminLink link);

    int deleteById(Integer id);

    int deleteByScenicId(Integer scenicId);

    List<ScenicAdminLink> selectAll(ScenicAdminLink link);

    List<ScenicAdminLink> selectByScenicId(Integer scenicId);

    ScenicAdminLink selectByAdminId(Integer adminId);
}
