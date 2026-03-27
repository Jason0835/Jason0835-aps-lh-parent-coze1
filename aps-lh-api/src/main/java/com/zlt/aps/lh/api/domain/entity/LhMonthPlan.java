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
 * 月度生产计划实体类
 *
 * @author zlt
 * @date 2026-03-23
 */
@ApiModel(value = "月度生产计划对象", description = "月度生产计划表实体对象")
@Data
@TableName(value = "T_LH_MONTH_PLAN")
public class LhMonthPlan extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 计划月份
     */
    @ApiModelProperty(value = "计划月份", name = "planMonth")
    @TableField(value = "PLAN_MONTH")
    private String planMonth;

    /**
     * 分厂编号
     */
    @ApiModelProperty(value = "分厂编号", name = "factoryCode")
    @TableField(value = "FACTORY_CODE")
    private String factoryCode;

    /**
     * 物料编码
     */
    @ApiModelProperty(value = "物料编码", name = "materialCode")
    @TableField(value = "MATERIAL_CODE")
    private String materialCode;

    /**
     * 物料名称
     */
    @ApiModelProperty(value = "物料名称", name = "materialName")
    @TableField(value = "MATERIAL_NAME")
    private String materialName;

    /**
     * 规格型号
     */
    @ApiModelProperty(value = "规格型号", name = "specModel")
    @TableField(value = "SPEC_MODEL")
    private String specModel;

    /**
     * 计划数量
     */
    @ApiModelProperty(value = "计划数量", name = "planQty")
    @TableField(value = "PLAN_QTY")
    private BigDecimal planQty;

    /**
     * 已排数量
     */
    @ApiModelProperty(value = "已排数量", name = "scheduledQty")
    @TableField(value = "SCHEDULED_QTY")
    private BigDecimal scheduledQty;

    /**
     * 未排数量
     */
    @ApiModelProperty(value = "未排数量", name = "unscheduledQty")
    @TableField(value = "UNSCHEDULED_QTY")
    private BigDecimal unscheduledQty;

    /**
     * 优先级
     */
    @ApiModelProperty(value = "优先级", name = "priority")
    @TableField(value = "PRIORITY")
    private Integer priority;

    /**
     * 计划来源
     */
    @ApiModelProperty(value = "计划来源", name = "planSource")
    @TableField(value = "PLAN_SOURCE")
    private String planSource;

    /**
     * 需求日期
     */
    @ApiModelProperty(value = "需求日期", name = "demandDate")
    @TableField(value = "DEMAND_DATE")
    private Date demandDate;

    /**
     * 计划状态(0-待排,1-部分排,2-已排完)
     */
    @ApiModelProperty(value = "计划状态", name = "planStatus")
    @TableField(value = "PLAN_STATUS")
    private String planStatus;
}
