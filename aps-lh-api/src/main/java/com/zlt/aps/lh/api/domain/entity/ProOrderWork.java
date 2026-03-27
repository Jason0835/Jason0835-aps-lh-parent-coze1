package com.zlt.aps.lh.api.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 生产工单实体类
 *
 * @author zlt
 * @date 2026-03-23
 */
@ApiModel(value = "生产工单对象", description = "生产工单表实体对象")
@Data
@TableName(value = "T_PRO_ORDER_WORK")
public class ProOrderWork extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 工单号
     */
    @ApiModelProperty(value = "工单号", name = "workOrderNo")
    @TableField(value = "WORK_ORDER_NO")
    private String workOrderNo;

    /**
     * SAP订单号
     */
    @ApiModelProperty(value = "SAP订单号", name = "sapOrderNo")
    @TableField(value = "SAP_ORDER_NO")
    private String sapOrderNo;

    /**
     * 批次号
     */
    @ApiModelProperty(value = "批次号", name = "batchNo")
    @TableField(value = "BATCH_NO")
    private String batchNo;

    /**
     * 物料编码
     */
    @ApiModelProperty(value = "物料编码", name = "materialCode")
    @TableField(value = "MATERIAL_CODE")
    private String materialCode;

    /**
     * 硫化机台编号
     */
    @ApiModelProperty(value = "硫化机台编号", name = "lhMachineCode")
    @TableField(value = "LH_MACHINE_CODE")
    private String lhMachineCode;

    /**
     * 计划数量
     */
    @ApiModelProperty(value = "计划数量", name = "planQty")
    @TableField(value = "PLAN_QTY")
    private BigDecimal planQty;

    /**
     * 已生产数量
     */
    @ApiModelProperty(value = "已生产数量", name = "producedQty")
    @TableField(value = "PRODUCED_QTY")
    private BigDecimal producedQty;

    /**
     * 计划开始时间
     */
    @ApiModelProperty(value = "计划开始时间", name = "planStartTime")
    @TableField(value = "PLAN_START_TIME")
    private Date planStartTime;

    /**
     * 计划结束时间
     */
    @ApiModelProperty(value = "计划结束时间", name = "planEndTime")
    @TableField(value = "PLAN_END_TIME")
    private Date planEndTime;

    /**
     * 实际开始时间
     */
    @ApiModelProperty(value = "实际开始时间", name = "actualStartTime")
    @TableField(value = "ACTUAL_START_TIME")
    private Date actualStartTime;

    /**
     * 实际结束时间
     */
    @ApiModelProperty(value = "实际结束时间", name = "actualEndTime")
    @TableField(value = "ACTUAL_END_TIME")
    private Date actualEndTime;

    /**
     * 工单状态(0-待执行,1-执行中,2-已完成,3-已取消)
     */
    @ApiModelProperty(value = "工单状态", name = "workOrderStatus")
    @TableField(value = "WORK_ORDER_STATUS")
    private String workOrderStatus;

    /**
     * 排程ID
     */
    @ApiModelProperty(value = "排程ID", name = "scheduleId")
    @TableField(value = "SCHEDULE_ID")
    private String scheduleId;
}
