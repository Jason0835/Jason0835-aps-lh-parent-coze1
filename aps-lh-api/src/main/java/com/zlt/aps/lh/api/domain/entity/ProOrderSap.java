package com.zlt.aps.lh.api.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * SAP生产订单实体类
 *
 * @author zlt
 * @date 2026-03-23
 */
@ApiModel(value = "SAP生产订单对象", description = "SAP生产订单表实体对象")
@Data
@TableName(value = "T_PRO_ORDER_SAP")
public class ProOrderSap extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * SAP订单号
     */
    @ApiModelProperty(value = "SAP订单号", name = "sapOrderNo")
    @TableField(value = "SAP_ORDER_NO")
    private String sapOrderNo;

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
     * 订单数量
     */
    @ApiModelProperty(value = "订单数量", name = "orderQty")
    @TableField(value = "ORDER_QTY")
    private BigDecimal orderQty;

    /**
     * 已生产数量
     */
    @ApiModelProperty(value = "已生产数量", name = "producedQty")
    @TableField(value = "PRODUCED_QTY")
    private BigDecimal producedQty;

    /**
     * 计划开始日期
     */
    @ApiModelProperty(value = "计划开始日期", name = "planStartDate")
    @TableField(value = "PLAN_START_DATE")
    private Date planStartDate;

    /**
     * 计划结束日期
     */
    @ApiModelProperty(value = "计划结束日期", name = "planEndDate")
    @TableField(value = "PLAN_END_DATE")
    private Date planEndDate;

    /**
     * 订单状态
     */
    @ApiModelProperty(value = "订单状态", name = "orderStatus")
    @TableField(value = "ORDER_STATUS")
    private String orderStatus;

    /**
     * 生产工厂
     */
    @ApiModelProperty(value = "生产工厂", name = "productionPlant")
    @TableField(value = "PRODUCTION_PLANT")
    private String productionPlant;

    /**
     * 优先级
     */
    @ApiModelProperty(value = "优先级", name = "priority")
    @TableField(value = "PRIORITY")
    private Integer priority;
}
