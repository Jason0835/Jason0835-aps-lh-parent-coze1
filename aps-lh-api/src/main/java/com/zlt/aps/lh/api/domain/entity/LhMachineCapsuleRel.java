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
 * 机台胶囊关系实体类
 *
 * @author zlt
 * @date 2026-03-23
 */
@ApiModel(value = "机台胶囊关系对象", description = "机台胶囊关系表实体对象")
@Data
@TableName(value = "T_LH_MACHINE_CAPSULE_REL")
public class LhMachineCapsuleRel extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 硫化机台编号
     */
    @ApiModelProperty(value = "硫化机台编号", name = "lhMachineCode")
    @TableField(value = "LH_MACHINE_CODE")
    private String lhMachineCode;

    /**
     * 胶囊编码
     */
    @ApiModelProperty(value = "胶囊编码", name = "capsuleCode")
    @TableField(value = "CAPSULE_CODE")
    private String capsuleCode;

    /**
     * 胶囊名称
     */
    @ApiModelProperty(value = "胶囊名称", name = "capsuleName")
    @TableField(value = "CAPSULE_NAME")
    private String capsuleName;

    /**
     * 胶囊类型
     */
    @ApiModelProperty(value = "胶囊类型", name = "capsuleType")
    @TableField(value = "CAPSULE_TYPE")
    private String capsuleType;

    /**
     * 当前使用次数
     */
    @ApiModelProperty(value = "当前使用次数", name = "currentUsageCount")
    @TableField(value = "CURRENT_USAGE_COUNT")
    private Integer currentUsageCount;

    /**
     * 最大使用次数
     */
    @ApiModelProperty(value = "最大使用次数", name = "maxUsageCount")
    @TableField(value = "MAX_USAGE_COUNT")
    private Integer maxUsageCount;

    /**
     * 更换日期
     */
    @ApiModelProperty(value = "更换日期", name = "changeDate")
    @TableField(value = "CHANGE_DATE")
    private Date changeDate;
}
