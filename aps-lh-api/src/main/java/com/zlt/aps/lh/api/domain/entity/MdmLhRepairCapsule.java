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
 * 硫化机修模具信息实体类
 *
 * @author 自动生成
 * @date 2026-03-23
 */
@ApiModel(value = "硫化机修模具信息对象", description = "硫化机修模具信息对象")
@Data
@TableName(value = "T_MDM_LH_REPAIR_CAPSULE")
public class MdmLhRepairCapsule extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 工厂编号
     */
    @ApiModelProperty(value = "工厂编号", name = "factoryCode")
    @TableField(value = "FACTORY_CODE")
    private String factoryCode;

    /**
     * 模具编号
     */
    @ApiModelProperty(value = "模具编号", name = "capsuleCode")
    @TableField(value = "CAPSULE_CODE")
    private String capsuleCode;

    /**
     * 模具名称
     */
    @ApiModelProperty(value = "模具名称", name = "capsuleName")
    @TableField(value = "CAPSULE_NAME")
    private String capsuleName;

    /**
     * 模具类型
     */
    @ApiModelProperty(value = "模具类型", name = "capsuleType")
    @TableField(value = "CAPSULE_TYPE")
    private String capsuleType;

    /**
     * 维修状态
     */
    @ApiModelProperty(value = "维修状态", name = "repairStatus")
    @TableField(value = "REPAIR_STATUS")
    private String repairStatus;

    /**
     * 维修开始时间
     */
    @ApiModelProperty(value = "维修开始时间", name = "repairStartTime")
    @TableField(value = "REPAIR_START_TIME")
    private Date repairStartTime;

    /**
     * 维修结束时间
     */
    @ApiModelProperty(value = "维修结束时间", name = "repairEndTime")
    @TableField(value = "REPAIR_END_TIME")
    private Date repairEndTime;

    /**
     * 预计维修时长(小时)
     */
    @ApiModelProperty(value = "预计维修时长(小时)", name = "expectedRepairHours")
    @TableField(value = "EXPECTED_REPAIR_HOURS")
    private Integer expectedRepairHours;

    /**
     * 维修原因
     */
    @ApiModelProperty(value = "维修原因", name = "repairReason")
    @TableField(value = "REPAIR_REASON")
    private String repairReason;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注", name = "remark")
    @TableField(value = "REMARK")
    private String remark;

    /**
     * 状态
     */
    @ApiModelProperty(value = "状态", name = "status")
    @TableField(value = "STATUS")
    private String status;
}
