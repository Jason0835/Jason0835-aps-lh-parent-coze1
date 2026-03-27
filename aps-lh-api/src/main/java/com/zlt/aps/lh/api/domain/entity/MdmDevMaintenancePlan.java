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
 * 设备维保计划实体类
 *
 * @author 自动生成
 * @date 2026-03-23
 */
@ApiModel(value = "设备维保计划对象", description = "设备维保计划对象")
@Data
@TableName(value = "T_MDM_DEV_MAINTENANCE_PLAN")
public class MdmDevMaintenancePlan extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 工厂编号
     */
    @ApiModelProperty(value = "工厂编号", name = "factoryCode")
    @TableField(value = "FACTORY_CODE")
    private String factoryCode;

    /**
     * 机台编号
     */
    @ApiModelProperty(value = "机台编号", name = "machineCode")
    @TableField(value = "MACHINE_CODE")
    private String machineCode;

    /**
     * 机台名称
     */
    @ApiModelProperty(value = "机台名称", name = "machineName")
    @TableField(value = "MACHINE_NAME")
    private String machineName;

    /**
     * 维保类型
     */
    @ApiModelProperty(value = "维保类型", name = "maintenanceType")
    @TableField(value = "MAINTENANCE_TYPE")
    private String maintenanceType;

    /**
     * 维保项目
     */
    @ApiModelProperty(value = "维保项目", name = "maintenanceItem")
    @TableField(value = "MAINTENANCE_ITEM")
    private String maintenanceItem;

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
     * 计划状态
     */
    @ApiModelProperty(value = "计划状态", name = "planStatus")
    @TableField(value = "PLAN_STATUS")
    private String planStatus;

    /**
     * 执行人
     */
    @ApiModelProperty(value = "执行人", name = "executor")
    @TableField(value = "EXECUTOR")
    private String executor;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注", name = "remark")
    @TableField(value = "REMARK")
    private String remark;
}
