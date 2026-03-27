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
 * 首检结果实体类
 *
 * @author zlt
 * @date 2026-03-23
 */
@ApiModel(value = "首检结果对象", description = "首检结果表实体对象")
@Data
@TableName(value = "T_LH_FIRST_CHECK_RESULT")
public class LhFirstCheckResult extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 批次号
     */
    @ApiModelProperty(value = "批次号", name = "batchNo")
    @TableField(value = "BATCH_NO")
    private String batchNo;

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
     * 计划生产数量
     */
    @ApiModelProperty(value = "计划生产数量", name = "planQty")
    @TableField(value = "PLAN_QTY")
    private Integer planQty;

    /**
     * 首检数量
     */
    @ApiModelProperty(value = "首检数量", name = "checkQty")
    @TableField(value = "CHECK_QTY")
    private Integer checkQty;

    /**
     * 首检状态(0-待首检,1-首检合格,2-首检不合格)
     */
    @ApiModelProperty(value = "首检状态", name = "checkStatus")
    @TableField(value = "CHECK_STATUS")
    private String checkStatus;

    /**
     * 首检时间
     */
    @ApiModelProperty(value = "首检时间", name = "checkTime")
    @TableField(value = "CHECK_TIME")
    private Date checkTime;

    /**
     * 检验员
     */
    @ApiModelProperty(value = "检验员", name = "inspector")
    @TableField(value = "INSPECTOR")
    private String inspector;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注", name = "remark")
    @TableField(value = "REMARK")
    private String remark;
}
