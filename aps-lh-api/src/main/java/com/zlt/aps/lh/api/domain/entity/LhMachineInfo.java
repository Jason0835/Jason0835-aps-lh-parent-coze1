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
 * 硫化机台信息实体类
 *
 * @author zlt
 * @date 2026-03-23
 */
@ApiModel(value = "硫化机台信息对象", description = "硫化机台信息表实体对象")
@Data
@TableName(value = "T_LH_MACHINE_INFO")
public class LhMachineInfo extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 分厂编号
     */
    @ApiModelProperty(value = "分厂编号", name = "factoryCode")
    @TableField(value = "FACTORY_CODE")
    private String factoryCode;

    /**
     * 硫化机台编号
     */
    @ApiModelProperty(value = "硫化机台编号", name = "lhMachineCode")
    @TableField(value = "LH_MACHINE_CODE")
    private String lhMachineCode;

    /**
     * 硫化机台名称
     */
    @ApiModelProperty(value = "硫化机台名称", name = "lhMachineName")
    @TableField(value = "LH_MACHINE_NAME")
    private String lhMachineName;

    /**
     * 机台状态(0-停用,1-启用)
     */
    @ApiModelProperty(value = "机台状态", name = "machineStatus")
    @TableField(value = "MACHINE_STATUS")
    private String machineStatus;

    /**
     * 机台类型
     */
    @ApiModelProperty(value = "机台类型", name = "machineType")
    @TableField(value = "MACHINE_TYPE")
    private String machineType;

    /**
     * 英寸
     */
    @ApiModelProperty(value = "英寸", name = "proSize")
    @TableField(value = "PRO_SIZE")
    private String proSize;

    /**
     * 单台模数
     */
    @ApiModelProperty(value = "单台模数", name = "mouldQty")
    @TableField(value = "MOULD_QTY")
    private Integer mouldQty;

    /**
     * 胶囊编码
     */
    @ApiModelProperty(value = "胶囊编码", name = "capsuleCode")
    @TableField(value = "CAPSULE_CODE")
    private String capsuleCode;

    /**
     * 机台排序号
     */
    @ApiModelProperty(value = "机台排序号", name = "machineOrder")
    @TableField(value = "MACHINE_ORDER")
    private Integer machineOrder;

    /**
     * 投产日期
     */
    @ApiModelProperty(value = "投产日期", name = "productionDate")
    @TableField(value = "PRODUCTION_DATE")
    private Date productionDate;
}
