package com.zlt.aps.lh.event;

import com.zlt.aps.lh.api.event.ScheduleEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 排程事件发布器
 * 
 * <p>观察者模式 - 负责发布事件并通知所有监听器</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
@Component
public class ScheduleEventPublisher {

    @Autowired(required = false)
    private List<ScheduleEventListener> listeners = new ArrayList<>();

    /** 已排序的监听器列表 */
    private List<ScheduleEventListener> sortedListeners;

    @PostConstruct
    public void init() {
        // 按优先级排序
        sortedListeners = new CopyOnWriteArrayList<>(listeners);
        sortedListeners.sort(new Comparator<ScheduleEventListener>() {
            @Override
            public int compare(ScheduleEventListener l1, ScheduleEventListener l2) {
                return Integer.compare(l1.getOrder(), l2.getOrder());
            }
        });
        
        log.info("排程事件发布器初始化完成，注册监听器数量: {}", sortedListeners.size());
        for (ScheduleEventListener listener : sortedListeners) {
            log.info("  - {}", listener.getListenerName());
        }
    }

    /**
     * 发布事件
     *
     * @param event 排程事件
     */
    public void publishEvent(ScheduleEvent event) {
        if (event == null) {
            return;
        }
        
        log.debug("发布事件: {} - {}", event.getEventType(), event.getDescription());
        
        // 通知所有支持该事件的监听器
        for (ScheduleEventListener listener : sortedListeners) {
            try {
                if (listener.supports(event.getEventType().getCode())) {
                    listener.onEvent(event);
                }
            } catch (Exception e) {
                log.error("事件监听器[{}]处理异常: {}", listener.getListenerName(), e.getMessage(), e);
            }
        }
    }

    /**
     * 添加监听器
     *
     * @param listener 监听器
     */
    public void addListener(ScheduleEventListener listener) {
        if (listener != null && !sortedListeners.contains(listener)) {
            sortedListeners.add(listener);
            sortedListeners.sort(new Comparator<ScheduleEventListener>() {
                @Override
                public int compare(ScheduleEventListener l1, ScheduleEventListener l2) {
                    return Integer.compare(l1.getOrder(), l2.getOrder());
                }
            });
        }
    }

    /**
     * 移除监听器
     *
     * @param listener 监听器
     */
    public void removeListener(ScheduleEventListener listener) {
        sortedListeners.remove(listener);
    }
}
