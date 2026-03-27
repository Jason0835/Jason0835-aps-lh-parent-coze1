package com.zlt.aps.lh.service;

import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;

import java.util.Map;

/**
 * 胎胚库存约束服务接口
 * 
 * <p>处理胎胚库存相关的约束逻辑</p>
 *
 * @author zlt
 * @date 2026-03-24
 */
public interface EmbryoStockConstraintService {

    /**
     * 检查SKU的胎胚库存约束
     * 
     * <p>约束规则：</p>
     * <ul>
     *   <li>若成型硫化配比 <= 1:2，正常消化胎胚，排程不调整</li>
     *   <li>若成型硫化配比 > 1:2 且成型可供硫化时长 <= 1个班，硫化机减半停机</li>
     * </ul>
     *
     * @param context 排程上下文
     * @param skuInfo SKU信息
     * @return 约束结果
     */
    EmbryoConstraintResult checkConstraint(ScheduleContext context, SkuScheduleInfo skuInfo);

    /**
     * 调整班次计划量以符合胎胚库存约束
     *
     * @param context 排程上下文
     * @param skuInfo SKU信息
     * @param shiftPlanMap 原始班次计划量
     * @return 调整后的班次计划量
     */
    Map<Integer, Integer> adjustShiftPlanByEmbryoConstraint(ScheduleContext context, 
            SkuScheduleInfo skuInfo, Map<Integer, Integer> shiftPlanMap);

    /**
     * 计算胎胚可供硫化时长
     *
     * @param embryoStock 胎胚库存
     * @param sulphurMachineCount 硫化机台数
     * @param mouldQty 模数
     * @param sulphurTimeSeconds 硫化时间(秒)
     * @return 可供硫化时长(小时)
     */
    double calculateEmbryoAvailableHours(Integer embryoStock, int sulphurMachineCount, 
            int mouldQty, int sulphurTimeSeconds);

    /**
     * 计算成型硫化配比
     *
     * @param context 排程上下文
     * @param skuInfo SKU信息
     * @return 成型硫化配比
     */
    double calculateMouldingSulphurRatio(ScheduleContext context, SkuScheduleInfo skuInfo);

    /**
     * 胎胚库存约束结果
     */
    class EmbryoConstraintResult {
        /** 是否通过约束 */
        private boolean passed;
        /** 约束类型 */
        private ConstraintType constraintType;
        /** 建议调整的硫化机台数 */
        private Integer suggestedMachineCount;
        /** 建议调整的计划量 */
        private Integer suggestedPlanQty;
        /** 约束说明 */
        private String message;

        public enum ConstraintType {
            /** 无约束 */
            NONE,
            /** 正常消化 */
            NORMAL_DIGEST,
            /** 需要减半停机 */
            HALF_STOP,
            /** 胎胚不足，无法排产 */
            INSUFFICIENT
        }

        public static EmbryoConstraintResult pass() {
            EmbryoConstraintResult result = new EmbryoConstraintResult();
            result.setPassed(true);
            result.setConstraintType(ConstraintType.NONE);
            return result;
        }

        public static EmbryoConstraintResult normalDigest() {
            EmbryoConstraintResult result = new EmbryoConstraintResult();
            result.setPassed(true);
            result.setConstraintType(ConstraintType.NORMAL_DIGEST);
            result.setMessage("成型硫化配比<=1:2，正常消化胎胚");
            return result;
        }

        public static EmbryoConstraintResult halfStop(int suggestedMachineCount) {
            EmbryoConstraintResult result = new EmbryoConstraintResult();
            result.setPassed(false);
            result.setConstraintType(ConstraintType.HALF_STOP);
            result.setSuggestedMachineCount(suggestedMachineCount);
            result.setMessage("成型硫化配比>1:2且可供硫化时长<=1班，建议减半停机");
            return result;
        }

        public static EmbryoConstraintResult insufficient() {
            EmbryoConstraintResult result = new EmbryoConstraintResult();
            result.setPassed(false);
            result.setConstraintType(ConstraintType.INSUFFICIENT);
            result.setMessage("胎胚库存不足，无法排产");
            return result;
        }

        // getter/setter
        public boolean isPassed() {
            return passed;
        }

        public void setPassed(boolean passed) {
            this.passed = passed;
        }

        public ConstraintType getConstraintType() {
            return constraintType;
        }

        public void setConstraintType(ConstraintType constraintType) {
            this.constraintType = constraintType;
        }

        public Integer getSuggestedMachineCount() {
            return suggestedMachineCount;
        }

        public void setSuggestedMachineCount(Integer suggestedMachineCount) {
            this.suggestedMachineCount = suggestedMachineCount;
        }

        public Integer getSuggestedPlanQty() {
            return suggestedPlanQty;
        }

        public void setSuggestedPlanQty(Integer suggestedPlanQty) {
            this.suggestedPlanQty = suggestedPlanQty;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}
