package com.zlt.aps.lh.api.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 排程结果响应对象
 *
 * @author zlt
 * @date 2026-03-23
 */
@ApiModel(value = "排程结果响应对象", description = "排程结果响应对象")
@Data
public class LhScheduleResultVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 排程ID
     */
    @ApiModelProperty(value = "排程ID", name = "scheduleId")
    private String scheduleId;

    /**
     * 排程批次号
     */
    @ApiModelProperty(value = "排程批次号", name = "scheduleBatchNo")
    private String scheduleBatchNo;

    /**
     * 排程状态
     */
    @ApiModelProperty(value = "排程状态", name = "scheduleStatus")
    private String scheduleStatus;

    /**
     * 排程类型
     */
    @ApiModelProperty(value = "排程类型", name = "scheduleType")
    private String scheduleType;

    /**
     * 排程开始时间
     */
    @ApiModelProperty(value = "排程开始时间", name = "scheduleStartTime")
    private Date scheduleStartTime;

    /**
     * 排程结束时间
     */
    @ApiModelProperty(value = "排程结束时间", name = "scheduleEndTime")
    private Date scheduleEndTime;

    /**
     * 总排程数量
     */
    @ApiModelProperty(value = "总排程数量", name = "totalScheduleQty")
    private BigDecimal totalScheduleQty;

    /**
     * 总机台数
     */
    @ApiModelProperty(value = "总机台数", name = "totalMachineCount")
    private Integer totalMachineCount;

    /**
     * 已使用机台数
     */
    @ApiModelProperty(value = "已使用机台数", name = "usedMachineCount")
    private Integer usedMachineCount;

    /**
     * 排程明细列表
     */
    @ApiModelProperty(value = "排程明细列表", name = "scheduleDetails")
    private List<ScheduleDetailVO> scheduleDetails;

    /**
     * 未排程明细列表
     */
    @ApiModelProperty(value = "未排程明细列表", name = "unscheduledDetails")
    private List<UnscheduledDetailVO> unscheduledDetails;

    /**
     * 排程明细VO
     */
    @ApiModel(value = "排程明细VO", description = "排程明细VO")
    @Data
    public static class ScheduleDetailVO implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 硫化机台编号
         */
        @ApiModelProperty(value = "硫化机台编号", name = "lhMachineCode")
        private String lhMachineCode;

        /**
         * 硫化机台名称
         */
        @ApiModelProperty(value = "硫化机台名称", name = "lhMachineName")
        private String lhMachineName;

        /**
         * 班次
         */
        @ApiModelProperty(value = "班次", name = "shift")
        private String shift;

        /**
         * 物料编码
         */
        @ApiModelProperty(value = "物料编码", name = "materialCode")
        private String materialCode;

        /**
         * 物料名称
         */
        @ApiModelProperty(value = "物料名称", name = "materialName")
        private String materialName;

        /**
         * 计划数量
         */
        @ApiModelProperty(value = "计划数量", name = "planQty")
        private BigDecimal planQty;

        /**
         * 批次号
         */
        @ApiModelProperty(value = "批次号", name = "batchNo")
        private String batchNo;

        /**
         * 模具编码
         */
        @ApiModelProperty(value = "模具编码", name = "mouldCode")
        private String mouldCode;

        /**
         * 模具名称
         */
        @ApiModelProperty(value = "模具名称", name = "mouldName")
        private String mouldName;

        /**
         * 计划开始时间
         */
        @ApiModelProperty(value = "计划开始时间", name = "planStartTime")
        private Date planStartTime;

        /**
         * 计划结束时间
         */
        @ApiModelProperty(value = "计划结束时间", name = "planEndTime")
        private Date planEndTime;
    }

    /**
     * 未排程明细VO
     */
    @ApiModel(value = "未排程明细VO", description = "未排程明细VO")
    @Data
    public static class UnscheduledDetailVO implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 物料编码
         */
        @ApiModelProperty(value = "物料编码", name = "materialCode")
        private String materialCode;

        /**
         * 物料名称
         */
        @ApiModelProperty(value = "物料名称", name = "materialName")
        private String materialName;

        /**
         * 未排数量
         */
        @ApiModelProperty(value = "未排数量", name = "unscheduledQty")
        private BigDecimal unscheduledQty;

        /**
         * 未排原因
         */
        @ApiModelProperty(value = "未排原因", name = "unscheduledReason")
        private String unscheduledReason;
    }
}
