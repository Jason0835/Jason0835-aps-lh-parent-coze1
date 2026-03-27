package com.zlt.aps.lh.decorator;

import com.zlt.aps.lh.api.dto.ScheduleContext;
import lombok.extern.slf4j.Slf4j;

/**
 * 性能监控日志装饰器
 * 
 * <p>添加性能监控功能，记录执行时间和内存使用情况</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
public class PerformanceLogDecorator extends AbstractLogDecorator {

    /** 性能警告阈值(毫秒) */
    private long warningThresholdMs;

    public PerformanceLogDecorator(ScheduleLoggable decorated) {
        super(decorated);
        this.warningThresholdMs = 5000; // 默认5秒
    }

    public PerformanceLogDecorator(ScheduleLoggable decorated, long warningThresholdMs) {
        super(decorated);
        this.warningThresholdMs = warningThresholdMs;
    }

    @Override
    protected void beforeExecute(ScheduleContext context, String operationName) {
        super.beforeExecute(context, operationName);
        
        // 记录内存使用情况
        Runtime runtime = Runtime.getRuntime();
        long usedMemory = runtime.totalMemory() - runtime.freeMemory();
        log.debug("  执行前内存使用: {} MB", usedMemory / 1024 / 1024);
    }

    @Override
    protected void afterExecute(ScheduleContext context, String operationName, 
            long duration, boolean success, String errorMessage) {
        super.afterExecute(context, operationName, duration, success, errorMessage);
        
        // 记录执行后内存使用情况
        Runtime runtime = Runtime.getRuntime();
        long usedMemory = runtime.totalMemory() - runtime.freeMemory();
        log.debug("  执行后内存使用: {} MB", usedMemory / 1024 / 1024);
        
        // 性能警告
        if (duration > warningThresholdMs) {
            log.warn("  [性能警告] 操作[{}]执行时间超过阈值: {}ms > {}ms", 
                    operationName, duration, warningThresholdMs);
        }
    }

    /**
     * 设置性能警告阈值
     *
     * @param thresholdMs 阈值(毫秒)
     */
    public void setWarningThreshold(long thresholdMs) {
        this.warningThresholdMs = thresholdMs;
    }
}
