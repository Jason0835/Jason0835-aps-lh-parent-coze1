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
 * 硫化排程各班次完成量实体类
 *
 * @author 自动生成
 * @date 2026-03-23
 */
@ApiModel(value = "硫化排程各班次完成量对象", description = "硫化排程各班次完成量")
@Data
@TableName(value = "T_LH_SHIFT_FINISH_QTY")
public class LhShiftFinishQty extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 工单号，自动生成，批次号+4位定长自增序号
     */
    @ApiModelProperty(value = "工单号，自动生成，批次号+4位定长自增序号", name = "orderNo")
    @TableField(value = "ORDER_NO")
    private String orderNo;

    /**
     * 排程日期
     */
    @ApiModelProperty(value = "排程日期", name = "scheduleDate")
    @TableField(value = "SCHEDULE_DATE")
    private Date scheduleDate;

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
     * 一班完成量
     */
    @ApiModelProperty(value = "一班完成量", name = "class1FinishQty")
    @TableField(value = "CLASS1_FINISH_QTY")
    private Integer class1FinishQty = 0;

    /**
     * 二班完成量
     */
    @ApiModelProperty(value = "二班完成量", name = "class2FinishQty")
    @TableField(value = "CLASS2_FINISH_QTY")
    private Integer class2FinishQty = 0;

    /**
     * 三班完成量
     */
    @ApiModelProperty(value = "三班完成量", name = "class3FinishQty")
    @TableField(value = "CLASS3_FINISH_QTY")
    private Integer class3FinishQty = 0;

    /**
     * 四班完成量
     */
    @ApiModelProperty(value = "四班完成量", name = "class4FinishQty")
    @TableField(value = "CLASS4_FINISH_QTY")
    private Integer class4FinishQty = 0;

    /**
     * 五班完成量
     */
    @ApiModelProperty(value = "五班完成量", name = "class5FinishQty")
    @TableField(value = "CLASS5_FINISH_QTY")
    private Integer class5FinishQty = 0;

    /**
     * 六班完成量
     */
    @ApiModelProperty(value = "六班完成量", name = "class6FinishQty")
    @TableField(value = "CLASS6_FINISH_QTY")
    private Integer class6FinishQty = 0;

    /**
     * 七班完成量
     */
    @ApiModelProperty(value = "七班完成量", name = "class7FinishQty")
    @TableField(value = "CLASS7_FINISH_QTY")
    private Integer class7FinishQty = 0;

    /**
     * 八班完成量
     */
    @ApiModelProperty(value = "八班完成量", name = "class8FinishQty")
    @TableField(value = "CLASS8_FINISH_QTY")
    private Integer class8FinishQty = 0;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注", name = "remark")
    @TableField(value = "REMARK")
    private String remark;

    /**
     * 版本号
     */
    @ApiModelProperty(value = "版本号", name = "dataVersion")
    @TableField(value = "DATA_VERSION")
    private String dataVersion;

    /**
     * 删除标识：0--正常，1-删除
     */
    @ApiModelProperty(value = "删除标识：0--正常，1-删除", name = "isDelete")
    @TableField(value = "IS_DELETE")
    private Integer isDelete;
}
