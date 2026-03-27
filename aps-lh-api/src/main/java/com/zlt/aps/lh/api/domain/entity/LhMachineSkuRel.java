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
 * 机台SKU关系实体类
 *
 * @author zlt
 * @date 2026-03-23
 */
@ApiModel(value = "机台SKU关系对象", description = "机台SKU关系表实体对象")
@Data
@TableName(value = "T_LH_MACHINE_SKU_REL")
public class LhMachineSkuRel extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 硫化机台编号
     */
    @ApiModelProperty(value = "硫化机台编号", name = "lhMachineCode")
    @TableField(value = "LH_MACHINE_CODE")
    private String lhMachineCode;

    /**
     * 物料编码
     */
    @ApiModelProperty(value = "物料编码", name = "materialCode")
    @TableField(value = "MATERIAL_CODE")
    private String materialCode;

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
     * 是否首检机台(0-否,1-是)
     */
    @ApiModelProperty(value = "是否首检机台", name = "isFirstCheck")
    @TableField(value = "IS_FIRST_CHECK")
    private String isFirstCheck;

    /**
     * 是否允许生产(0-否,1-是)
     */
    @ApiModelProperty(value = "是否允许生产", name = "isAllowed")
    @TableField(value = "IS_ALLOWED")
    private String isAllowed;
}
