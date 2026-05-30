package com.example.entity.scenic;

public class ScenicAdminLink {

    private Integer id;
    private Integer scenicId;
    private Integer adminId;
    private String createTime;
    private String scenicName;
    private String adminName;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getScenicId() { return scenicId; }
    public void setScenicId(Integer scenicId) { this.scenicId = scenicId; }

    public Integer getAdminId() { return adminId; }
    public void setAdminId(Integer adminId) { this.adminId = adminId; }

    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }

    public String getScenicName() { return scenicName; }
    public void setScenicName(String scenicName) { this.scenicName = scenicName; }

    public String getAdminName() { return adminName; }
    public void setAdminName(String adminName) { this.adminName = adminName; }
}
