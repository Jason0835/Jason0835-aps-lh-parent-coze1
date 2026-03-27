package com.zlt.aps.lh.decorator;

import org.springframework.stereotype.Component;

/**
 * 日志装饰器工厂
 * 
 * <p>创建不同类型的日志装饰器</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Component
public class LogDecoratorFactory {

    /**
     * 创建详细日志装饰器
     *
     * @param loggable 被装饰对象
     * @return 装饰后的对象
     */
    public ScheduleLoggable createDetailLogDecorator(ScheduleLoggable loggable) {
        return new DetailLogDecorator(loggable);
    }

    /**
     * 创建性能监控日志装饰器
     *
     * @param loggable 被装饰对象
     * @return 装饰后的对象
     */
    public ScheduleLoggable createPerformanceLogDecorator(ScheduleLoggable loggable) {
        return new PerformanceLogDecorator(loggable);
    }

    /**
     * 创建性能监控日志装饰器（自定义阈值）
     *
     * @param loggable 被装饰对象
     * @param warningThresholdMs 性能警告阈值(毫秒)
     * @return 装饰后的对象
     */
    public ScheduleLoggable createPerformanceLogDecorator(ScheduleLoggable loggable, 
            long warningThresholdMs) {
        return new PerformanceLogDecorator(loggable, warningThresholdMs);
    }

    /**
     * 创建完整日志装饰器（详细日志+性能监控）
     *
     * @param loggable 被装饰对象
     * @return 装饰后的对象
     */
    public ScheduleLoggable createFullLogDecorator(ScheduleLoggable loggable) {
        ScheduleLoggable decorated = new DetailLogDecorator(loggable);
        decorated = new PerformanceLogDecorator(decorated);
        return decorated;
    }

    /**
     * 创建完整日志装饰器（自定义性能阈值）
     *
     * @param loggable 被装饰对象
     * @param warningThresholdMs 性能警告阈值(毫秒)
     * @return 装饰后的对象
     */
    public ScheduleLoggable createFullLogDecorator(ScheduleLoggable loggable, 
            long warningThresholdMs) {
        ScheduleLoggable decorated = new DetailLogDecorator(loggable);
        decorated = new PerformanceLogDecorator(decorated, warningThresholdMs);
        return decorated;
    }
}
