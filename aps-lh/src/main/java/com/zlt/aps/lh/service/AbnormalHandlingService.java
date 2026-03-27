package com.zlt.aps.lh.service;

import com.zlt.aps.lh.api.dto.ScheduleContext;

/**
 * 异动能力处理服务接口
 * 
 * <p>处理生产过程中的异常情况</p>
 * <p>异常类型：</p>
 * <ul>
 *   <li>机问题（设备故障、模具故障）</li>
 *   <li>料问题（胎胚质量问题、胎胚待料）</li>
 *   <li>法问题（制造示方调整、文字示方调整）</li>
 * </ul>
 *
 * @author zlt
 * @date 2026-03-24
 */
public interface AbnormalHandlingService {

    /**
     * 处理设备故障
     * 
     * <p>处理逻辑：</p>
     * <ul>
     *   <li>有空闲机台可转机：按照当前规格完成情况判定是否可以甩单，计算转机台时间和剩余产能</li>
     *   <li>无空闲机台但可释放产能：设备维修完成时间超2个班的，根据故障机台所产规格适配其他设备</li>
     *   <li>无空闲机台且无可释放产能：异常停机</li>
     * </ul>
     *
     * @param context 排程上下文
     * @param machineCode 故障机台编码
     * @param estimatedRepairHours 预计维修时长(小时)
     * @return 处理结果
     */
    AbnormalHandleResult handleEquipmentFailure(ScheduleContext context, 
            String machineCode, int estimatedRepairHours);

    /**
     * 处理模具故障
     * 
     * <p>处理逻辑：</p>
     * <ul>
     *   <li>有空闲机台和模具：转机台并计算剩余产能</li>
     *   <li>无空闲机台但有空闲模具：换新模具继续生产</li>
     *   <li>有空闲机台但无空闲模具：根据模具类型找同类型在机模具</li>
     *   <li>无空闲机台无空闲模具：异常停机</li>
     * </ul>
     *
     * @param context 排程上下文
     * @param mouldCode 故障模具编码
     * @param machineCode 当前机台编码
     * @return 处理结果
     */
    AbnormalHandleResult handleMouldFailure(ScheduleContext context, 
            String mouldCode, String machineCode);

    /**
     * 处理胎胚质量问题
     * 
     * <p>处理逻辑：</p>
     * <ul>
     *   <li>有可用同规格替代胎胚：替换问题胎胚，计算切换时间和剩余产能</li>
     *   <li>无可用替代胎胚：异常待料</li>
     * </ul>
     *
     * @param context 排程上下文
     * @param embryoCode 问题胎胚编码
     * @param machineCode 当前机台编码
     * @return 处理结果
     */
    AbnormalHandleResult handleEmbryoQualityIssue(ScheduleContext context, 
            String embryoCode, String machineCode);

    /**
     * 处理胎胚待料
     * 
     * <p>处理逻辑：</p>
     * <ul>
     *   <li>若SKU的成型硫化配比 <= 1:2：硫化正常消化胎胚，排程不调整</li>
     *   <li>若SKU的成型硫化配比 > 1:2 且成型可供硫化时长 <= 1个班：硫化机减半停机</li>
     * </ul>
     *
     * @param context 排程上下文
     * @param materialCode 物料编码
     * @return 处理结果
     */
    AbnormalHandleResult handleEmbryoShortage(ScheduleContext context, String materialCode);

    /**
     * 处理制造示方调整
     * 
     * <p>处理逻辑：</p>
     * <ul>
     *   <li>原规格的示方关停，新规格的示方启用</li>
     *   <li>原规格的胎胚库存，继续按原规格硫化</li>
     *   <li>新规格的胎胚，供给新的硫化规格</li>
     * </ul>
     *
     * @param context 排程上下文
     * @param oldSpecCode 原规格代号
     * @param newSpecCode 新规格代号
     * @return 处理结果
     */
    AbnormalHandleResult handleSpecificationChange(ScheduleContext context, 
            String oldSpecCode, String newSpecCode);

    /**
     * 处理文字示方调整
     * 
     * <p>处理流程：</p>
     * <ol>
     *   <li>排计划时：安排下午14点停机，中班计划不下</li>
     *   <li>当天更新：6-13点通知更新，硫化计划不能更新示方书版本</li>
     *   <li>示方更新：下交替计划，按换活字块处理</li>
     *   <li>等模具更换完成后，加硫化计划</li>
     * </ol>
     *
     * @param context 排程上下文
     * @param materialCode 物料编码
     * @return 处理结果
     */
    AbnormalHandleResult handleTextSpecificationChange(ScheduleContext context, String materialCode);

    /**
     * 触发成型排程联动
     * 
     * <p>当硫化排程调整后，联动调整成型排程</p>
     *
     * @param context 排程上下文
     * @param materialCode 物料编码
     * @param adjustQty 调整量
     */
    void triggerMouldingScheduleLinkage(ScheduleContext context, 
            String materialCode, int adjustQty);

    /**
     * 异常处理结果
     */
    class AbnormalHandleResult {
        /** 处理状态 */
        private HandleStatus status;
        /** 目标机台编码 */
        private String targetMachineCode;
        /** 目标模具编码 */
        private String targetMouldCode;
        /** 调整的计划量 */
        private int adjustedQty;
        /** 消息 */
        private String message;

        public enum HandleStatus {
            /** 成功 */
            SUCCESS,
            /** 需要转机台 */
            NEED_TRANSFER,
            /** 需要换模 */
            NEED_CHANGE_MOULD,
            /** 异常停机 */
            ABNORMAL_STOP,
            /** 异常待料 */
            ABNORMAL_WAITING,
            /** 无法处理 */
            CANNOT_HANDLE
        }

        public static AbnormalHandleResult success(String message) {
            AbnormalHandleResult result = new AbnormalHandleResult();
            result.status = HandleStatus.SUCCESS;
            result.message = message;
            return result;
        }

        public static AbnormalHandleResult needTransfer(String targetMachine, int adjustedQty) {
            AbnormalHandleResult result = new AbnormalHandleResult();
            result.status = HandleStatus.NEED_TRANSFER;
            result.targetMachineCode = targetMachine;
            result.adjustedQty = adjustedQty;
            result.message = "需要转机台: " + targetMachine;
            return result;
        }

        public static AbnormalHandleResult needChangeMould(String targetMould) {
            AbnormalHandleResult result = new AbnormalHandleResult();
            result.status = HandleStatus.NEED_CHANGE_MOULD;
            result.targetMouldCode = targetMould;
            result.message = "需要换模: " + targetMould;
            return result;
        }

        public static AbnormalHandleResult abnormalStop(String reason) {
            AbnormalHandleResult result = new AbnormalHandleResult();
            result.status = HandleStatus.ABNORMAL_STOP;
            result.message = "异常停机: " + reason;
            return result;
        }

        public static AbnormalHandleResult abnormalWaiting(String reason) {
            AbnormalHandleResult result = new AbnormalHandleResult();
            result.status = HandleStatus.ABNORMAL_WAITING;
            result.message = "异常待料: " + reason;
            return result;
        }

        public static AbnormalHandleResult cannotHandle(String reason) {
            AbnormalHandleResult result = new AbnormalHandleResult();
            result.status = HandleStatus.CANNOT_HANDLE;
            result.message = "无法处理: " + reason;
            return result;
        }

        // getter methods
        public HandleStatus getStatus() {
            return status;
        }

        public String getTargetMachineCode() {
            return targetMachineCode;
        }

        public String getTargetMouldCode() {
            return targetMouldCode;
        }

        public int getAdjustedQty() {
            return adjustedQty;
        }

        public String getMessage() {
            return message;
        }
    }
}
