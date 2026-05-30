package com.example.entity.scenic;

public class ScenicCollect {

    /**主键ID */
    private Integer id;
    /**商品ID */
    private Integer scenicId;
    private String scenicName;
    private String scenicCover;
    /**用户ID */
    private Integer userId;
    private String userName;
    /**收藏时间 */
    private String time;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getScenicId() {
        return scenicId;
    }

    public void setScenicId(Integer scenicId) {
        this.scenicId = scenicId;
    }

    public String getScenicName() {
        return scenicName;
    }

    public void setScenicName(String scenicName) {
        this.scenicName = scenicName;
    }

    public String getScenicCover() { return scenicCover; }

    public void setScenicCover(String scenicCover) { this.scenicCover = scenicCover; }

    public Integer getUserId() { return userId; }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }
}