package com.zlt.aps.lh.event.listener;

import com.zlt.aps.lh.api.event.ScheduleEvent;
import com.zlt.aps.lh.api.event.ScheduleEventType;
import com.zlt.aps.lh.event.ScheduleEventListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 通知事件监听器
 * 
 * <p>负责向外部系统发送排程结果通知</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
@Component
public class NotificationEventListener implements ScheduleEventListener {

    @Override
    public void onEvent(ScheduleEvent event) {
        ScheduleEventType eventType = event.getEventType();
        
        switch (eventType) {
            case SCHEDULE_COMPLETE:
                handleScheduleComplete(event);
                break;
            case SCHEDULE_FAILED:
                handleScheduleFailed(event);
                break;
            case PUBLISH_COMPLETE:
                handlePublishComplete(event);
                break;
            case PUBLISH_FAILED:
                handlePublishFailed(event);
                break;
            default:
                break;
        }
    }

    @Override
    public boolean supports(String eventType) {
        // 只支持通知类事件
        return ScheduleEventType.SCHEDULE_COMPLETE.getCode().equals(eventType)
                || ScheduleEventType.SCHEDULE_FAILED.getCode().equals(eventType)
                || ScheduleEventType.PUBLISH_COMPLETE.getCode().equals(eventType)
                || ScheduleEventType.PUBLISH_FAILED.getCode().equals(eventType);
    }

    @Override
    public String getListenerName() {
        return "通知事件监听器";
    }

    @Override
    public int getOrder() {
        return 10;
    }

    private void handleScheduleComplete(ScheduleEvent event) {
        log.info("发送排程完成通知: {}", event.getBatchNo());
        // TODO: 实现通知逻辑（如发送邮件、消息推送等）
    }

    private void handleScheduleFailed(ScheduleEvent event) {
        log.info("发送排程失败通知: {}", event.getBatchNo());
        // TODO: 实现失败通知逻辑
    }

    private void handlePublishComplete(ScheduleEvent event) {
        log.info("发送发布完成通知: {}", event.getBatchNo());
        // TODO: 实现发布完成通知逻辑
    }

    private void handlePublishFailed(ScheduleEvent event) {
        log.info("发送发布失败通知: {}", event.getBatchNo());
        // TODO: 实现发布失败通知逻辑
    }
}
