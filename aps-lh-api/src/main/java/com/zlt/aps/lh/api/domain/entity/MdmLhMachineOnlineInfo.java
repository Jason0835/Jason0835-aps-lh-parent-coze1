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
 * 硫化机上线信息实体类
 *
 * @author 自动生成
 * @date 2026-03-23
 */
@ApiModel(value = "硫化机上线信息对象", description = "硫化机上线信息对象")
@Data
@TableName(value = "T_MDM_LH_MACHINE_ONLINE_INFO")
public class MdmLhMachineOnlineInfo extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 分厂编号
     */
    @ApiModelProperty(value = "分厂编号", name = "factoryCode")
    @TableField(value = "FACTORY_CODE")
    private String factoryCode;

    /**
     * 机台编号
     */
    @ApiModelProperty(value = "机台编号", name = "machineCode")
    @TableField(value = "MACHINE_CODE")
    private String machineCode;

    /**
     * 机台名称
     */
    @ApiModelProperty(value = "机台名称", name = "machineName")
    @TableField(value = "MACHINE_NAME")
    private String machineName;

    /**
     * 机台类型
     */
    @ApiModelProperty(value = "机台类型", name = "machineType")
    @TableField(value = "MACHINE_TYPE")
    private String machineType;

    /**
     * 寸口
     */
    @ApiModelProperty(value = "寸口", name = "dimension")
    @TableField(value = "DIMENSION")
    private BigDecimal dimension;

    /**
     * 班制
     */
    @ApiModelProperty(value = "班制", name = "classShift")
    @TableField(value = "CLASS_SHIFT")
    private String classShift;

    /**
     * 模台数
     */
    @ApiModelProperty(value = "模台数", name = "maxMoldNum")
    @TableField(value = "MAX_MOLD_NUM")
    private Integer maxMoldNum;

    /**
     * 状态
     */
    @ApiModelProperty(value = "状态", name = "status")
    @TableField(value = "STATUS")
    private String status;

    /**
     * 上线日期
     */
    @ApiModelProperty(value = "上线日期", name = "onlineDate")
    @TableField(value = "ONLINE_DATE")
    private Date onlineDate;

    /**
     * 下线日期
     */
    @ApiModelProperty(value = "下线日期", name = "offlineDate")
    @TableField(value = "OFFLINE_DATE")
    private Date offlineDate;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注", name = "remark")
    @TableField(value = "REMARK")
    private String remark;
}
