package com.zlt.aps.lh.api.domain.model;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 模具信息模型
 *
 * @author zlt
 * @date 2026-03-23
 */
@Data
public class MouldInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 模具编码
     */
    private String mouldCode;

    /**
     * 模具名称
     */
    private String mouldName;

    /**
     * 模具类型
     */
    private String mouldType;

    /**
     * 模具规格
     */
    private String mouldSpec;

    /**
     * 英寸
     */
    private String proSize;

    /**
     * 当前状态(0-在库,1-使用中,2-维修中,3-报废)
     */
    private String currentStatus;

    /**
     * 当前所在机台
     */
    private String currentMachineCode;

    /**
     * 累计使用次数
     */
    private Integer totalUsageCount;

    /**
     * 最大使用次数
     */
    private Integer maxUsageCount;

    /**
     * 上次维护日期
     */
    private Date lastMaintenanceDate;

    /**
     * 下次维护日期
     */
    private Date nextMaintenanceDate;

    /**
     * 关联物料编码
     */
    private String materialCode;

    /**
     * 是否共用模具
     */
    private Boolean isShared;

    /**
     * 定点机台编码
     */
    private String specifiedMachineCode;
}
