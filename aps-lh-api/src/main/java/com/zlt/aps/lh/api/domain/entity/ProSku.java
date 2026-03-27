package com.zlt.aps.lh.api.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * SKU主数据实体类
 *
 * @author zlt
 * @date 2026-03-23
 */
@ApiModel(value = "SKU主数据对象", description = "SKU主数据表实体对象")
@Data
@TableName(value = "T_PRO_SKU")
public class ProSku extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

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
     * 英寸
     */
    @ApiModelProperty(value = "英寸", name = "proSize")
    @TableField(value = "PRO_SIZE")
    private String proSize;

    /**
     * 轮胎类型(PCR/TBR/LSR等)
     */
    @ApiModelProperty(value = "轮胎类型", name = "tireType")
    @TableField(value = "TIRE_TYPE")
    private String tireType;

    /**
     * SKU类型(普通/关键/重点)
     */
    @ApiModelProperty(value = "SKU类型", name = "skuType")
    @TableField(value = "SKU_TYPE")
    private String skuType;

    /**
     * 标准硫化时间(分钟)
     */
    @ApiModelProperty(value = "标准硫化时间(分钟)", name = "standardTime")
    @TableField(value = "STANDARD_TIME")
    private BigDecimal standardTime;

    /**
     * 单模产量
     */
    @ApiModelProperty(value = "单模产量", name = "singleMouldOutput")
    @TableField(value = "SINGLE_MOULD_OUTPUT")
    private Integer singleMouldOutput;

    /**
     * 基本单位
     */
    @ApiModelProperty(value = "基本单位", name = "baseUnit")
    @TableField(value = "BASE_UNIT")
    private String baseUnit;

    /**
     * 物料状态(0-禁用,1-启用)
     */
    @ApiModelProperty(value = "物料状态", name = "materialStatus")
    @TableField(value = "MATERIAL_STATUS")
    private String materialStatus;
}
