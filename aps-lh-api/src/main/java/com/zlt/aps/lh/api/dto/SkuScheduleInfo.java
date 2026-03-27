package com.zlt.aps.lh.api.dto;

import com.zlt.aps.lh.api.enums.PriorityLevelEnum;
import com.zlt.aps.lh.api.enums.SkuScheduleTypeEnum;
import com.zlt.aps.lh.api.enums.SkuStatusEnum;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * SKU排程信息DTO
 * 
 * <p>封装单个SKU在排程过程中的所有相关信息</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Data
public class SkuScheduleInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    // ==================== 基础信息 ====================

    /** 物料编码 */
    private String materialCode;

    /** 物料描述 */
    private String materialDesc;

    /** 规格代码 */
    private String specCode;

    /** 规格描述 */
    private String specDesc;

    /** 胎胚代码 */
    private String embryoCode;

    /** 胎胚描述 */
    private String embryoDesc;

    /** 产品结构 */
    private String structureName;

    /** 英寸 */
    private String proSize;

    // ==================== 计划信息 ====================

    /** 月度计划量 */
    private Integer monthPlanQty;

    /** 已完成合格量 */
    private Integer completedQty;

    /** 硫化余量 = 月度计划量 - 已完成合格量 */
    private Integer sulphurSurplusQty;

    /** 日计划量 */
    private Integer dailyPlanQty;

    /** 待排产量 */
    private Integer pendingScheduleQty;

    // ==================== 状态信息 ====================

    /** 排程类型 (续作/新增) */
    private SkuScheduleTypeEnum scheduleType;

    /** SKU状态 (常规/收尾) */
    private SkuStatusEnum skuStatus;

    /** 优先级 */
    private PriorityLevelEnum priority;

    /** 是否有发货锁定 */
    private Boolean hasDeliveryLock;

    /** 发货锁定日期 */
    private Date deliveryLockDate;

    /** 延误天数 */
    private Integer delayDays;

    // ==================== 产能信息 ====================

    /** 单班硫化量 */
    private Integer singleShiftCapacity;

    /** 硫化时长(秒) */
    private Integer sulphurTime;

    /** 可用模数 */
    private Integer availableMouldQty;

    /** 使用模数 */
    private Integer useMouldQty;

    // ==================== 库存信息 ====================

    /** 胎胚库存 */
    private Integer embryoStock;

    /** 胎胚可供硫化时长(小时) */
    private Double embryoAvailableHours;

    // ==================== 机台匹配信息 ====================

    /** 当前在产机台编码(续作时有值) */
    private String currentMachineCode;

    /** 候选机台列表 */
    private String candidateMachineCodes;

    /** 匹配的机台编码 */
    private String matchedMachineCode;

    /** 匹配的模具编码 */
    private String matchedMouldCode;

    // ==================== 排程结果 ====================

    /** 是否已排产 */
    private Boolean scheduled;

    /** 未排产原因 */
    private String unscheduledReason;

    /** 开产时间 */
    private Date productionStartTime;

    /** 收尾时间 */
    private Date productionEndTime;

    /** 班次计划量 Map<班次code, 计划量> */
    private java.util.Map<Integer, Integer> shiftPlanQtyMap;

    /**
     * 计算硫化余量
     */
    public void calculateSurplus() {
        if (monthPlanQty != null && completedQty != null) {
            this.sulphurSurplusQty = monthPlanQty - completedQty;
        }
    }

    /**
     * 判断是否为收尾SKU
     *
     * @param eightShiftCapacity 机台8班总产能
     * @return true-收尾, false-常规
     */
    public boolean isEndingSku(int eightShiftCapacity) {
        return sulphurSurplusQty != null && sulphurSurplusQty <= eightShiftCapacity;
    }

    /**
     * 获取优先级排序值(值越小优先级越高)
     *
     * @return 排序值
     */
    public int getPriorityOrder() {
        int baseOrder = priority != null ? priority.getOrder() : 100;
        
        // 有发货锁定的优先
        if (Boolean.TRUE.equals(hasDeliveryLock)) {
            baseOrder -= 50;
        }
        
        // 延误越久越优先
        if (delayDays != null && delayDays > 0) {
            baseOrder -= delayDays;
        }
        
        return baseOrder;
    }
}
