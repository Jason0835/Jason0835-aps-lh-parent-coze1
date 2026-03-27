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
 * 模具主数据实体类
 *
 * @author zlt
 * @date 2026-03-23
 */
@ApiModel(value = "模具主数据对象", description = "模具主数据表实体对象")
@Data
@TableName(value = "T_PRO_MOULD")
public class ProMould extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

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
     * 模具类型
     */
    @ApiModelProperty(value = "模具类型", name = "mouldType")
    @TableField(value = "MOULD_TYPE")
    private String mouldType;

    /**
     * 模具规格
     */
    @ApiModelProperty(value = "模具规格", name = "mouldSpec")
    @TableField(value = "MOULD_SPEC")
    private String mouldSpec;

    /**
     * 英寸
     */
    @ApiModelProperty(value = "英寸", name = "proSize")
    @TableField(value = "PRO_SIZE")
    private String proSize;

    /**
     * 当前状态(0-在库,1-使用中,2-维修中,3-报废)
     */
    @ApiModelProperty(value = "当前状态", name = "currentStatus")
    @TableField(value = "CURRENT_STATUS")
    private String currentStatus;

    /**
     * 当前所在机台
     */
    @ApiModelProperty(value = "当前所在机台", name = "currentMachineCode")
    @TableField(value = "CURRENT_MACHINE_CODE")
    private String currentMachineCode;

    /**
     * 累计使用次数
     */
    @ApiModelProperty(value = "累计使用次数", name = "totalUsageCount")
    @TableField(value = "TOTAL_USAGE_COUNT")
    private Integer totalUsageCount;

    /**
     * 最大使用次数
     */
    @ApiModelProperty(value = "最大使用次数", name = "maxUsageCount")
    @TableField(value = "MAX_USAGE_COUNT")
    private Integer maxUsageCount;

    /**
     * 上次维护日期
     */
    @ApiModelProperty(value = "上次维护日期", name = "lastMaintenanceDate")
    @TableField(value = "LAST_MAINTENANCE_DATE")
    private Date lastMaintenanceDate;

    /**
     * 下次维护日期
     */
    @ApiModelProperty(value = "下次维护日期", name = "nextMaintenanceDate")
    @TableField(value = "NEXT_MAINTENANCE_DATE")
    private Date nextMaintenanceDate;
}
