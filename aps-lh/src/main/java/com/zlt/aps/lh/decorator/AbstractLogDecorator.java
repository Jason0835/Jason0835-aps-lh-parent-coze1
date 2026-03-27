package com.zlt.aps.lh.decorator;

import com.zlt.aps.lh.api.dto.ScheduleContext;
import lombok.extern.slf4j.Slf4j;

/**
 * 日志装饰器抽象类
 * 
 * <p>装饰器模式 - 为排程操作添加日志增强功能</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
public abstract class AbstractLogDecorator implements ScheduleLoggable {

    /** 被装饰的对象 */
    protected ScheduleLoggable decorated;

    public AbstractLogDecorator(ScheduleLoggable decorated) {
        this.decorated = decorated;
    }

    @Override
    public Object execute(ScheduleContext context) {
        long startTime = System.currentTimeMillis();
        String operationName = getOperationName();
        
        // 执行前日志
        beforeExecute(context, operationName);
        
        try {
            // 执行实际操作
            Object result = decorated.execute(context);
            
            // 执行后日志
            long duration = System.currentTimeMillis() - startTime;
            afterExecute(context, operationName, duration, true, null);
            
            return result;
            
        } catch (Exception e) {
            // 异常日志
            long duration = System.currentTimeMillis() - startTime;
            afterExecute(context, operationName, duration, false, e.getMessage());
            
            throw e;
        }
    }

    @Override
    public String getOperationName() {
        return decorated.getOperationName();
    }

    @Override
    public String getBusinessCode() {
        return decorated.getBusinessCode();
    }

    /**
     * 执行前处理
     *
     * @param context 排程上下文
     * @param operationName 操作名称
     */
    protected void beforeExecute(ScheduleContext context, String operationName) {
        log.info("========== 开始执行: {} ==========", operationName);
        context.addLog(operationName, getBusinessCode(), "开始执行");
    }

    /**
     * 执行后处理
     *
     * @param context 排程上下文
     * @param operationName 操作名称
     * @param duration 执行时长(ms)
     * @param success 是否成功
     * @param errorMessage 错误信息
     */
    protected void afterExecute(ScheduleContext context, String operationName, 
            long duration, boolean success, String errorMessage) {
        if (success) {
            log.info("========== 执行完成: {}，耗时: {}ms ==========", operationName, duration);
            context.addLog(operationName, getBusinessCode(), 
                    String.format("执行完成，耗时: %dms", duration));
        } else {
            log.error("========== 执行失败: {}，耗时: {}ms，错误: {} ==========", 
                    operationName, duration, errorMessage);
            context.addLog(operationName, getBusinessCode(), 
                    String.format("执行失败，耗时: %dms，错误: %s", duration, errorMessage));
        }
    }
}
