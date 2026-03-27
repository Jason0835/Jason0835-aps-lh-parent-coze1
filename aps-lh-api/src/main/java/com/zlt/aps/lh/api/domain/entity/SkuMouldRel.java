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
 * SKU与模具关系实体类
 *
 * @author zlt
 * @date 2026-03-23
 */
@ApiModel(value = "SKU与模具关系对象", description = "SKU与模具关系表实体对象")
@Data
@TableName(value = "T_MDM_SKU_MOULD_REL")
public class SkuMouldRel extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 物料编码
     */
    @ApiModelProperty(value = "物料编码", name = "materialCode")
    @TableField(value = "MATERIAL_CODE")
    private String materialCode;

    /**
     * 模具编码
     */
    @ApiModelProperty(value = "模具编码", name = "mouldCode")
    @TableField(value = "MOULD_CODE")
    private String mouldCode;

    /**
     * 模具名称
     */
    @ApiModelProperty(value = "模具名称", name = "mouldName")
    @TableField(value = "MOULD_NAME")
    private String mouldName;

    /**
     * 模具状态
     */
    @ApiModelProperty(value = "模具状态", name = "mouldStatus")
    @TableField(value = "MOULD_STATUS")
    private String mouldStatus;

    /**
     * 模具可用日期
     */
    @ApiModelProperty(value = "模具可用日期", name = "availableDate")
    @TableField(value = "AVAILABLE_DATE")
    private Date availableDate;

    /**
     * 是否共用模具(0-否,1-是)
     */
    @ApiModelProperty(value = "是否共用模具", name = "isShared")
    @TableField(value = "IS_SHARED")
    private String isShared;

    /**
     * 定点机台编码
     */
    @ApiModelProperty(value = "定点机台编码", name = "specifiedMachineCode")
    @TableField(value = "SPECIFIED_MACHINE_CODE")
    private String specifiedMachineCode;
}
