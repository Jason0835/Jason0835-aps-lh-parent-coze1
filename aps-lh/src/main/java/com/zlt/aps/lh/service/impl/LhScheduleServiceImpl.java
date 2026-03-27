package com.zlt.aps.lh.service.impl;

import com.zlt.aps.lh.api.domain.entity.LhScheduleResult;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.event.ScheduleEvent;
import com.zlt.aps.lh.api.event.ScheduleEventType;
import com.zlt.aps.lh.engine.DefaultScheduleProcessor;
import com.zlt.aps.lh.event.ScheduleEventPublisher;
import com.zlt.aps.lh.service.ILhScheduleService;
import com.zlt.aps.lh.validator.ValidateResult;
import com.zlt.aps.lh.validator.ValidatorChain;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 硫化排程服务实现
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
@Service
public class LhScheduleServiceImpl implements ILhScheduleService {

    @Autowired
    private DefaultScheduleProcessor scheduleProcessor;

    @Autowired
    private ValidatorChain validatorChain;

    @Autowired
    private ScheduleEventPublisher eventPublisher;

    @Override
    public ScheduleContext executeSchedule(Date scheduleDate) {
        return executeSchedule(null, scheduleDate);
    }

    @Override
    public ScheduleContext executeSchedule(String factoryCode, Date scheduleDate) {
        log.info("开始执行硫化排程，工厂: {}, 日期: {}", factoryCode, scheduleDate);
        
        // 创建排程上下文
        ScheduleContext context = createScheduleContext(factoryCode, scheduleDate);
        
        // 发布排程开始事件
        publishEvent(context, ScheduleEventType.SCHEDULE_START, "排程开始");
        
        try {
            // 执行校验链
            ValidateResult validateResult = validatorChain.validate(context);
            if (!validateResult.isSuccess()) {
                context.setErrorMessage(validateResult.getErrorMessage());
                context.setValidated(false);
                publishEvent(context, ScheduleEventType.SCHEDULE_FAILED, 
                        "校验失败: " + validateResult.getErrorMessage());
                return context;
            }
            
            context.setValidated(true);
            
            // 执行排程
            boolean success = scheduleProcessor.execute(context);
            
            if (success) {
                publishEvent(context, ScheduleEventType.SCHEDULE_COMPLETE, "排程完成");
            } else {
                publishEvent(context, ScheduleEventType.SCHEDULE_FAILED, 
                        "排程失败: " + context.getErrorMessage());
            }
            
            return context;
            
        } catch (Exception e) {
            log.error("排程执行异常", e);
            context.setErrorMessage("排程执行异常: " + e.getMessage());
            publishEvent(context, ScheduleEventType.SCHEDULE_FAILED, "排程异常: " + e.getMessage());
            return context;
        }
    }

    @Override
    public List<LhScheduleResult> getScheduleResult(String batchNo) {
        // TODO: 实现查询逻辑
        return null;
    }

    @Override
    public boolean publishScheduleResult(String batchNo) {
        log.info("发布排程结果，批次号: {}", batchNo);
        
        // TODO: 实现发布逻辑
        // 1. 查询排程结果
        // 2. 调用MES接口发布
        // 3. 更新发布状态
        
        return true;
    }

    @Override
    public boolean cancelSchedule(String batchNo) {
        log.info("取消排程，批次号: {}", batchNo);
        
        // TODO: 实现取消逻辑
        // 1. 检查排程状态
        // 2. 删除排程结果
        // 3. 更新状态
        
        return true;
    }

    @Override
    public String getScheduleStatus(String batchNo) {
        // TODO: 实现状态查询逻辑
        return null;
    }

    /**
     * 创建排程上下文
     */
    private ScheduleContext createScheduleContext(String factoryCode, Date scheduleDate) {
        ScheduleContext context = new ScheduleContext();
        context.setBatchNo(generateBatchNo());
        context.setFactoryCode(factoryCode);
        context.setScheduleDate(scheduleDate != null ? scheduleDate : getDefaultScheduleDate());
        return context;
    }

    /**
     * 生成批次号
     */
    private String generateBatchNo() {
        // 规则：LHPC+年月日+3位流水号
        // TODO: 实现正式的批次号生成逻辑
        return "LHPC" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 3);
    }

    /**
     * 获取默认排程日期(T+2)
     */
    private Date getDefaultScheduleDate() {
        return new Date(System.currentTimeMillis() + 2 * 24 * 60 * 60 * 1000L);
    }

    /**
     * 发布事件
     */
    private void publishEvent(ScheduleContext context, ScheduleEventType eventType, String description) {
        ScheduleEvent event = new ScheduleEvent(eventType, context.getBatchNo());
        event.setScheduleDate(context.getScheduleDate());
        event.setDescription(description);
        eventPublisher.publishEvent(event);
    }
}
