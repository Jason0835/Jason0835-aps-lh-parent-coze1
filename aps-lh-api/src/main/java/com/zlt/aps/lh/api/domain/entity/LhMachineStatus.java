package com.zlt.aps.lh.api.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 机台状态实体类
 *
 * @author zlt
 * @date 2026-03-23
 */
@ApiModel(value = "机台状态对象", description = "机台状态表实体对象")
@Data
@TableName(value = "T_LH_MACHINE_STATUS")
public class LhMachineStatus extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 硫化机台编号
     */
    @ApiModelProperty(value = "硫化机台编号", name = "lhMachineCode")
    @TableField(value = "LH_MACHINE_CODE")
    private String lhMachineCode;

    /**
     * 状态日期
     */
    @ApiModelProperty(value = "状态日期", name = "statusDate")
    @TableField(value = "STATUS_DATE")
    private Date statusDate;

    /**
     * 班次
     */
    @ApiModelProperty(value = "班次", name = "shift")
    @TableField(value = "SHIFT")
    private String shift;

    /**
     * 机台状态(0-停机,1-运行,2-维修,3-待机)
     */
    @ApiModelProperty(value = "机台状态", name = "machineStatus")
    @TableField(value = "MACHINE_STATUS")
    private String machineStatus;

    /**
     * 当前物料编码
     */
    @ApiModelProperty(value = "当前物料编码", name = "currentMaterialCode")
    @TableField(value = "CURRENT_MATERIAL_CODE")
    private String currentMaterialCode;

    /**
     * 当前模具编码
     */
    @ApiModelProperty(value = "当前模具编码", name = "currentMouldCode")
    @TableField(value = "CURRENT_MOULD_CODE")
    private String currentMouldCode;

    /**
     * 当前批次号
     */
    @ApiModelProperty(value = "当前批次号", name = "currentBatchNo")
    @TableField(value = "CURRENT_BATCH_NO")
    private String currentBatchNo;

    /**
     * 剩余产能
     */
    @ApiModelProperty(value = "剩余产能", name = "remainCapacity")
    @TableField(value = "REMAIN_CAPACITY")
    private Integer remainCapacity;

    /**
     * 计划开工时间
     */
    @ApiModelProperty(value = "计划开工时间", name = "planStartTime")
    @TableField(value = "PLAN_START_TIME")
    private Date planStartTime;

    /**
     * 计划完工时间
     */
    @ApiModelProperty(value = "计划完工时间", name = "planEndTime")
    @TableField(value = "PLAN_END_TIME")
    private Date planEndTime;
}
