package com.zlt.aps.lh.event.listener;

import com.zlt.aps.lh.api.event.ScheduleEvent;
import com.zlt.aps.lh.api.event.ScheduleEventType;
import com.zlt.aps.lh.event.ScheduleEventListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 日志事件监听器
 * 
 * <p>记录排程过程中的所有事件日志</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
@Component
public class LogEventListener implements ScheduleEventListener {

    @Override
    public void onEvent(ScheduleEvent event) {
        log.info("[事件日志] 类型: {}, 批次号: {}, 描述: {}, 时间: {}",
                event.getEventType().getDesc(),
                event.getBatchNo(),
                event.getDescription(),
                event.getEventTime());
    }

    @Override
    public boolean supports(String eventType) {
        // 支持所有事件类型
        return true;
    }

    @Override
    public String getListenerName() {
        return "日志事件监听器";
    }

    @Override
    public int getOrder() {
        // 优先级最高，最先执行
        return 1;
    }
}
