package com.example.entity.business;

/**
 * 门票订单详情实体，对应 ticket_order_detail 表
 */
public class TicketOrderDetail {

    /** 主键ID */
    private Integer id;
    /** 景点ID */
    private Integer scenicId;
    /** 门票ID */
    private Integer ticketId;
    /** 门票数量 */
    private Integer num;
    /** 订单ID */
    private Integer orderId;
    /** 景点图片（快照） */
    private String scenicCover;
    /** 景点名称（快照） */
    private String scenicName;
    /** 门票类型 */
    private String ticketType;
    /** 参观日期 */
    private String visitDate;
    /** 日历ID */
    private Integer calendarId;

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

    public Integer getTicketId() {
        return ticketId;
    }

    public void setTicketId(Integer ticketId) {
        this.ticketId = ticketId;
    }

    public Integer getNum() {
        return num;
    }

    public void setNum(Integer num) {
        this.num = num;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public String getScenicCover() {
        return scenicCover;
    }

    public void setScenicCover(String scenicCover) {
        this.scenicCover = scenicCover;
    }

    public String getScenicName() {
        return scenicName;
    }

    public void setScenicName(String scenicName) {
        this.scenicName = scenicName;
    }

    public String getTicketType() {
        return ticketType;
    }

    public void setTicketType(String ticketType) {
        this.ticketType = ticketType;
    }

    public String getVisitDate() {
        return visitDate;
    }

    public void setVisitDate(String visitDate) {
        this.visitDate = visitDate;
    }

    public Integer getCalendarId() {
        return calendarId;
    }

    public void setCalendarId(Integer calendarId) {
        this.calendarId = calendarId;
    }
}