package com.zlt.aps.lh.api.dto;

import com.zlt.aps.lh.api.domain.entity.*;
import lombok.Data;

import java.io.Serializable;
import java.util.*;

/**
 * 硫化排程上下文对象
 * 
 * <p>封装排程过程中需要的所有数据和中间状态，在整个排程流程中传递</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Data
public class ScheduleContext implements Serializable {

    private static final long serialVersionUID = 1L;

    // ==================== 基础信息 ====================

    /** 批次号 */
    private String batchNo;

    /** 排程日期 (T+2日) */
    private Date scheduleDate;

    /** 分厂编号 */
    private String factoryCode;

    /** 月计划需求版本 */
    private String monthPlanVersion;

    /** 月计划排产版本 */
    private String productionVersion;

    // ==================== 基础数据 ====================

    /** 月生产计划列表 */
    private List<FactoryMonthPlanProductionFinalResult> monthPlanList;

    /** 工作日历列表 */
    private List<MdmWorkCalendar> workCalendarList;

    /** SKU日硫化产能列表 */
    private List<MdmSkuLhCapacity> skuCapacityList;

    /** 硫化参数配置 */
    private LhParams lhParams;

    /** 设备计划停机列表 */
    private List<MdmDevicePlanShut> devicePlanShutList;

    /** SKU与模具关系列表 */
    private List<MdmSkuMouldRel> skuMouldRelList;

    /** 硫化机台信息列表 */
    private List<LhMachineInfo> machineInfoList;

    /** 模具清洗计划列表 */
    private List<LhCleaningPlan> cleaningPlanList;

    /** 月底计划余量列表 */
    private List<MdmMonthSurplus> monthSurplusList;

    /** 硫化排程各班次完成量列表 */
    private List<LhShiftFinishQty> shiftFinishQtyList;

    /** 物料信息列表 */
    private List<MdmMaterialInfo> materialInfoList;

    /** MES硫化在机信息列表 */
    private List<MdmLhMachineOnlineInfo> machineOnlineInfoList;

    /** 硫化定点机台信息列表 */
    private List<LhSpecifyMachine> specifyMachineList;

    /** 硫化机胶囊已使用次数列表 */
    private List<MdmLhRepairCapsule> repairCapsuleList;

    /** 设备保养(精度)计划列表 */
    private List<MdmDevMaintenancePlan> maintenancePlanList;

    // ==================== 中间计算结果 ====================

    /** SKU归集结果 - 按结构归集 */
    private Map<String, List<SkuScheduleInfo>> structureSkuMap;

    /** 续作SKU列表 */
    private List<SkuScheduleInfo> continueSkuList;

    /** 新增SKU列表 */
    private List<SkuScheduleInfo> newSkuList;

    /** 可用机台缓存 - key: skuCode, value: 可用机台列表 */
    private Map<String, List<LhMachineInfo>> availableMachineCache;

    /** 可用模具缓存 - key: skuCode, value: 可用模具列表 */
    private Map<String, List<MdmSkuMouldRel>> availableMouldCache;

    // ==================== 排程结果 ====================

    /** 排程结果列表 */
    private List<LhScheduleResult> scheduleResultList;

    /** 未排产结果列表 */
    private List<LhUnscheduledResult> unscheduledResultList;

    /** 模具交替计划列表 */
    private List<LhMouldChangePlan> mouldChangePlanList;

    // ==================== 约束计数器 ====================

    /** 当日换模次数计数器 */
    private MouldChangeCounter mouldChangeCounter;

    /** 首检任务计数器 */
    private FirstCheckCounter firstCheckCounter;

    // ==================== 日志记录 ====================

    /** 排程日志列表 */
    private List<LhScheduleProcessLog> processLogList;

    // ==================== 状态标识 ====================

    /** 是否校验通过 */
    private boolean validated;

    /** 错误信息 */
    private String errorMessage;

    /**
     * 添加处理日志
     *
     * @param title 标题
     * @param busiCode 业务编码
     * @param logDetail 日志明细
     */
    public void addLog(String title, String busiCode, String logDetail) {
        LhScheduleProcessLog log = new LhScheduleProcessLog();
        log.setBatchNo(this.batchNo);
        log.setTitle(title);
        log.setBusiCode(busiCode);
        log.setLogDetail(logDetail);
        if (this.processLogList == null) {
            this.processLogList = new ArrayList<>();
        }
        this.processLogList.add(log);
    }

    /**
     * 获取硫化参数值
     *
     * @param paramCode 参数编码
     * @return 参数值
     */
    public String getParamValue(String paramCode) {
        // TODO: 从lhParams中获取参数值
        return null;
    }

    /**
     * 获取硫化参数值(带默认值)
     *
     * @param paramCode 参数编码
     * @param defaultValue 默认值
     * @return 参数值
     */
    public String getParamValue(String paramCode, String defaultValue) {
        String value = getParamValue(paramCode);
        return value != null ? value : defaultValue;
    }
}
