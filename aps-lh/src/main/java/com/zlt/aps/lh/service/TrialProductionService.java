package com.zlt.aps.lh.service;

import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;

import java.util.List;

/**
 * 试制量试排产服务接口
 * 
 * <p>处理试制和量试的排产业务</p>
 * <p>业务规则：</p>
 * <ul>
 *   <li>试制、量试纳入周程调整</li>
 *   <li>单日上限2个（可配置），周日不做</li>
 *   <li>结构起产日不安排</li>
 *   <li>试制紧急可在锁定期3天内插单，普通在锁定期后1天可插单</li>
 *   <li>同一SKU的试制与量试要求在同一台成型机上生产</li>
 *   <li>试制只能排在白天（早班和中班7:30-15:00）</li>
 *   <li>量试开产日必须在白天（早班和中班）</li>
 * </ul>
 *
 * @author zlt
 * @date 2026-03-24
 */
public interface TrialProductionService {

    /**
     * 获取待排产的试制/量试SKU列表
     *
     * @param context 排程上下文
     * @return 试制/量试SKU列表
     */
    List<SkuScheduleInfo> getTrialProductionList(ScheduleContext context);

    /**
     * 检查是否可以安排试制/量试
     *
     * @param context 排程上下文
     * @param skuInfo SKU信息
     * @return true-可以安排, false-不可安排
     */
    boolean canScheduleTrial(ScheduleContext context, SkuScheduleInfo skuInfo);

    /**
     * 检查试制/量试前提条件
     * 
     * @param context 排程上下文
     * @param skuInfo SKU信息
     * @return 校验结果
     */
    TrialCheckResult checkPrerequisites(ScheduleContext context, SkuScheduleInfo skuInfo);

    /**
     * 获取当日已安排的试制/量试数量
     *
     * @param context 排程上下文
     * @return 已安排数量
     */
    int getTodayTrialCount(ScheduleContext context);

    /**
     * 检查是否是周日
     *
     * @param context 排程上下文
     * @return true-是周日, false-不是周日
     */
    boolean isSunday(ScheduleContext context);

    /**
     * 检查结构是否在起产日
     *
     * @param context 排程上下文
     * @param structureName 结构名称
     * @return true-在起产日, false-不在起产日
     */
    boolean isStructureStartupDay(ScheduleContext context, String structureName);

    /**
     * 安排试制/量试到合适机台
     *
     * @param context 排程上下文
     * @param skuInfo SKU信息
     * @return 排产结果
     */
    ScheduleResult scheduleTrial(ScheduleContext context, SkuScheduleInfo skuInfo);

    /**
     * 试制校验结果
     */
    class TrialCheckResult {
        private boolean passed;
        private String failReason;

        public static TrialCheckResult pass() {
            TrialCheckResult result = new TrialCheckResult();
            result.passed = true;
            return result;
        }

        public static TrialCheckResult fail(String reason) {
            TrialCheckResult result = new TrialCheckResult();
            result.passed = false;
            result.failReason = reason;
            return result;
        }

        public boolean isPassed() {
            return passed;
        }

        public String getFailReason() {
            return failReason;
        }
    }

    /**
     * 排产结果
     */
    class ScheduleResult {
        private boolean success;
        private String machineCode;
        private String message;

        public static ScheduleResult success(String machineCode) {
            ScheduleResult result = new ScheduleResult();
            result.success = true;
            result.machineCode = machineCode;
            return result;
        }

        public static ScheduleResult fail(String message) {
            ScheduleResult result = new ScheduleResult();
            result.success = false;
            result.message = message;
            return result;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMachineCode() {
            return machineCode;
        }

        public String getMessage() {
            return message;
        }
    }
}
