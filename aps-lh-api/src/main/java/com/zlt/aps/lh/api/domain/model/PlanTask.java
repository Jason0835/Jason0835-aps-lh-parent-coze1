package com.zlt.aps.lh.api.domain.model;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 排产任务信息模型
 *
 * @author zlt
 * @date 2026-03-23
 */
@Data
public class PlanTask implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 月度计划ID
     */
    private String monthPlanId;

    /**
     * 物料编码
     */
    private String materialCode;

    /**
     * 物料名称
     */
    private String materialName;

    /**
     * 规格型号
     */
    private String specModel;

    /**
     * 英寸
     */
    private String proSize;

    /**
     * SKU类型
     */
    private String skuType;

    /**
     * 计划数量
     */
    private BigDecimal planQty;

    /**
     * 已排数量
     */
    private BigDecimal scheduledQty;

    /**
     * 待排数量
     */
    private BigDecimal pendingQty;

    /**
     * 优先级
     */
    private Integer priority;

    /**
     * 需求日期
     */
    private Date demandDate;

    /**
     * 计划来源
     */
    private String planSource;

    /**
     * 标准硫化时间(分钟)
     */
    private BigDecimal standardTime;

    /**
     * 单模产量
     */
    private Integer singleMouldOutput;

    /**
     * 模具编码
     */
    private String mouldCode;

    /**
     * 模具名称
     */
    private String mouldName;

    /**
     * 是否共用模具
     */
    private Boolean isSharedMould;

    /**
     * 定点机台编码
     */
    private String specifiedMachineCode;

    /**
     * 分厂编号
     */
    private String factoryCode;

    /**
     * 计划月份
     */
    private String planMonth;
}
