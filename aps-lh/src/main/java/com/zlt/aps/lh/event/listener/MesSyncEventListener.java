package com.zlt.aps.lh.event.listener;

import com.zlt.aps.lh.api.event.ScheduleEvent;
import com.zlt.aps.lh.api.event.ScheduleEventType;
import com.zlt.aps.lh.event.ScheduleEventListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * MES同步事件监听器
 * 
 * <p>负责将排程结果同步到MES系统</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
@Component
public class MesSyncEventListener implements ScheduleEventListener {

    @Override
    public void onEvent(ScheduleEvent event) {
        ScheduleEventType eventType = event.getEventType();
        
        if (eventType == ScheduleEventType.PUBLISH_COMPLETE) {
            syncToMes(event);
        }
    }

    @Override
    public boolean supports(String eventType) {
        return ScheduleEventType.PUBLISH_COMPLETE.getCode().equals(eventType);
    }

    @Override
    public String getListenerName() {
        return "MES同步事件监听器";
    }

    @Override
    public int getOrder() {
        return 20;
    }

    private void syncToMes(ScheduleEvent event) {
        log.info("同步排程结果到MES: {}", event.getBatchNo());
        // TODO: 实现MES同步逻辑
        // 1. 获取排程结果数据
        // 2. 转换为MES需要的格式
        // 3. 调用MES接口发送数据
    }
}
