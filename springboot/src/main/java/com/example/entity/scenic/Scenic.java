package com.example.entity.scenic;

import java.math.BigDecimal;

public class Scenic {

    /**景点ID */
    private Integer id;
    /**名称 */
    private String name;
    /**简介 */
    private String description;
    /**详情 */
    private String content;
    /**地址 */
    private String address;
    /**主题类型 */
    private Integer themeId;
    private String themeName;
    /**开放时间 */
    private String opentime;
    /**门票信息 */
    private String ticket;
    /**封面 */
    private String cover;
    /**VR全景链接 */
    private String vrUrl;
    /**介绍视频链接 */
    private String videoUrl;
    /**评分 */
    private BigDecimal rating;
    /**访问量 */
    private Integer visitCount;
    /**推荐*/
    private String recommend;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getThemeId() { return themeId; }

    public void setThemeId(Integer themeId) { this.themeId = themeId; }

    public String getThemeName() { return themeName; }

    public void setThemeName(String themeName) { this.themeName = themeName; }

    public String getOpentime() {
        return opentime;
    }

    public void setOpentime(String opentime) {
        this.opentime = opentime;
    }

    public String getTicket() {
        return ticket;
    }

    public void setTicket(String ticket) {
        this.ticket = ticket;
    }

    public String getCover() {
        return cover;
    }

    public void setCover(String cover) {
        this.cover = cover;
    }

    public String getVrUrl() {
        return vrUrl;
    }

    public void setVrUrl(String vrUrl) {
        this.vrUrl = vrUrl;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }

    public Integer getVisitCount() {
        return visitCount;
    }

    public void setVisitCount(Integer visitCount) {
        this.visitCount = visitCount;
    }

    public String getRecommend() {  return recommend; }

    public void setRecommend(String recommend) {
        this.recommend = recommend;
    }
}
