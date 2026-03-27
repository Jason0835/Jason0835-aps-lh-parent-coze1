package com.zlt.aps.lh.api.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 硫化排程请求DTO
 *
 * @author 自动生成
 * @date 2026-03-23
 */
@Data
public class ScheduleRequestDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 排程日期 (T+2日)
     */
    private Date scheduleDate;

    /**
     * 分厂编号
     */
    private String factoryCode;

    /**
     * 月计划需求版本
     */
    private String monthPlanVersion;

    /**
     * 月计划排产版本
     */
    private String productionVersion;

    /**
     * 计划月份
     */
    private String planMonth;

    /**
     * 班次
     */
    private String shift;
}
