package com.zlt.aps.lh.decorator;

import com.zlt.aps.lh.api.dto.ScheduleContext;
import lombok.extern.slf4j.Slf4j;

/**
 * 详细日志装饰器
 * 
 * <p>提供更详细的日志记录功能</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
public class DetailLogDecorator extends AbstractLogDecorator {

    public DetailLogDecorator(ScheduleLoggable decorated) {
        super(decorated);
    }

    @Override
    protected void beforeExecute(ScheduleContext context, String operationName) {
        super.beforeExecute(context, operationName);
        
        // 记录更详细的上下文信息
        logDetailContext(context);
    }

    @Override
    protected void afterExecute(ScheduleContext context, String operationName, 
            long duration, boolean success, String errorMessage) {
        super.afterExecute(context, operationName, duration, success, errorMessage);
        
        // 记录执行后的状态信息
        if (success) {
            logAfterStatus(context);
        }
    }

    /**
     * 记录详细上下文信息
     */
    private void logDetailContext(ScheduleContext context) {
        log.debug("  批次号: {}", context.getBatchNo());
        log.debug("  排程日期: {}", context.getScheduleDate());
        log.debug("  月计划版本: {}", context.getMonthPlanVersion());
        
        // 记录数据统计
        int monthPlanCount = context.getMonthPlanList() != null ? context.getMonthPlanList().size() : 0;
        int machineCount = context.getMachineInfoList() != null ? context.getMachineInfoList().size() : 0;
        
        log.debug("  月计划数量: {}", monthPlanCount);
        log.debug("  机台数量: {}", machineCount);
    }

    /**
     * 记录执行后状态
     */
    private void logAfterStatus(ScheduleContext context) {
        int scheduledCount = context.getScheduleResultList() != null ? 
                context.getScheduleResultList().size() : 0;
        int unscheduledCount = context.getUnscheduledResultList() != null ? 
                context.getUnscheduledResultList().size() : 0;
        int mouldChangeCount = context.getMouldChangePlanList() != null ? 
                context.getMouldChangePlanList().size() : 0;
        
        log.debug("  已排产SKU数量: {}", scheduledCount);
        log.debug("  未排产SKU数量: {}", unscheduledCount);
        log.debug("  模具交替计划数量: {}", mouldChangeCount);
    }
}
