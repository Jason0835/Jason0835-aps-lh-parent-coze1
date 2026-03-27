package com.zlt.aps.lh.api.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 硫化参数配置实体类
 *
 * @author zlt
 * @date 2026-03-23
 */
@ApiModel(value = "硫化参数配置对象", description = "硫化参数配置表实体对象")
@Data
@TableName(value = "T_LH_PARAMS")
public class LhParams extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 参数编码
     */
    @ApiModelProperty(value = "参数编码", name = "paramCode")
    @TableField(value = "PARAM_CODE")
    private String paramCode;

    /**
     * 参数名称
     */
    @ApiModelProperty(value = "参数名称", name = "paramName")
    @TableField(value = "PARAM_NAME")
    private String paramName;

    /**
     * 参数值
     */
    @ApiModelProperty(value = "参数值", name = "paramValue")
    @TableField(value = "PARAM_VALUE")
    private String paramValue;

    /**
     * 参数类型
     */
    @ApiModelProperty(value = "参数类型", name = "paramType")
    @TableField(value = "PARAM_TYPE")
    private String paramType;

    /**
     * 参数描述
     */
    @ApiModelProperty(value = "参数描述", name = "paramDesc")
    @TableField(value = "PARAM_DESC")
    private String paramDesc;

    /**
     * 是否启用(0-禁用,1-启用)
     */
    @ApiModelProperty(value = "是否启用", name = "enabled")
    @TableField(value = "ENABLED")
    private String enabled;
}
