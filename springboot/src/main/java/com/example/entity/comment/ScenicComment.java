package com.example.entity.comment;

public class ScenicComment {

    /**主键ID */
    private Integer id;
    /**评分 */
    private Double score;
    /**评价内容 */
    private String content;
    /**评价人 */
    private Integer userId;
    private String userName;
    private String userAvatar;
    /**时间 */
    private String time;
    /**景点ID */
    private Integer scenicId;
    private String scenicName;
    private String scenicCover;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserAvatar() {
        return userAvatar;
    }

    public void setUserAvatar(String userAvatar) {
        this.userAvatar = userAvatar;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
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

    public String getScenicCover() {
        return scenicCover;
    }

    public void setScenicCover(String scenicCover) {
        this.scenicCover = scenicCover;
    }
}
