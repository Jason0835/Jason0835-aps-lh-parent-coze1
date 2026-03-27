package com.zlt.aps.lh.api.event;

import java.io.Serializable;
import java.util.Date;

/**
 * 排程事件基类
 * 
 * <p>定义排程过程中发出的事件</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
public class ScheduleEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 事件ID */
    private String eventId;

    /** 事件类型 */
    private ScheduleEventType eventType;

    /** 批次号 */
    private String batchNo;

    /** 排程日期 */
    private Date scheduleDate;

    /** 事件时间 */
    private Date eventTime;

    /** 事件数据 */
    private Object eventData;

    /** 事件描述 */
    private String description;

    public ScheduleEvent() {
        this.eventTime = new Date();
    }

    public ScheduleEvent(ScheduleEventType eventType, String batchNo) {
        this();
        this.eventType = eventType;
        this.batchNo = batchNo;
    }

    // getter/setter
    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public ScheduleEventType getEventType() {
        return eventType;
    }

    public void setEventType(ScheduleEventType eventType) {
        this.eventType = eventType;
    }

    public String getBatchNo() {
        return batchNo;
    }

    public void setBatchNo(String batchNo) {
        this.batchNo = batchNo;
    }

    public Date getScheduleDate() {
        return scheduleDate;
    }

    public void setScheduleDate(Date scheduleDate) {
        this.scheduleDate = scheduleDate;
    }

    public Date getEventTime() {
        return eventTime;
    }

    public void setEventTime(Date eventTime) {
        this.eventTime = eventTime;
    }

    public Object getEventData() {
        return eventData;
    }

    public void setEventData(Object eventData) {
        this.eventData = eventData;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
