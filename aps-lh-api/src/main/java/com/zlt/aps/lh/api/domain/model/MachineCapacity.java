package com.zlt.aps.lh.api.domain.model;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 机台产能信息模型
 *
 * @author zlt
 * @date 2026-03-23
 */
@Data
public class MachineCapacity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 硫化机台编号
     */
    private String lhMachineCode;

    /**
     * 硫化机台名称
     */
    private String lhMachineName;

    /**
     * 机台类型
     */
    private String machineType;

    /**
     * 英寸
     */
    private String proSize;

    /**
     * 单台模数
     */
    private Integer mouldQty;

    /**
     * 班次
     */
    private String shift;

    /**
     * 班次有效时长(分钟)
     */
    private Integer shiftEffectiveMinutes;

    /**
     * 可用产能(分钟)
     */
    private Integer availableCapacity;

    /**
     * 已用产能(分钟)
     */
    private Integer usedCapacity;

    /**
     * 剩余产能(分钟)
     */
    private Integer remainCapacity;

    /**
     * 当前物料编码
     */
    private String currentMaterialCode;

    /**
     * 当前模具编码
     */
    private String currentMouldCode;

    /**
     * 当前批次号
     */
    private String currentBatchNo;

    /**
     * 机台状态(0-停机,1-运行,2-维修,3-待机)
     */
    private String machineStatus;

    /**
     * 是否首检机台
     */
    private Boolean isFirstCheck;

    /**
     * 计划开工时间
     */
    private Date planStartTime;

    /**
     * 计划完工时间
     */
    private Date planEndTime;
}
