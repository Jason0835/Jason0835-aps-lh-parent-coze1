package com.zlt.aps.lh.event;

import com.zlt.aps.lh.api.event.ScheduleEvent;

/**
 * 排程事件监听器接口
 * 
 * <p>观察者模式 - 定义事件监听器的行为</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
public interface ScheduleEventListener {

    /**
     * 处理事件
     *
     * @param event 排程事件
     */
    void onEvent(ScheduleEvent event);

    /**
     * 是否支持该事件类型
     *
     * @param eventType 事件类型
     * @return true-支持, false-不支持
     */
    boolean supports(String eventType);

    /**
     * 获取监听器名称
     *
     * @return 监听器名称
     */
    String getListenerName();

    /**
     * 获取监听器优先级(值越小优先级越高)
     *
     * @return 优先级
     */
    default int getOrder() {
        return 100;
    }
}
