package com.zlt.aps.lh.engine;

import com.zlt.aps.lh.api.constant.LhScheduleConstant;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.ScheduleRequestDTO;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;
import com.zlt.aps.lh.api.strategy.IScheduleStrategy;
import com.zlt.aps.lh.factory.AllStrategyFactory;
import com.zlt.aps.lh.service.ScheduleExecuteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 默认硫化排程处理器
 * 
 * <p>实现硫化排程的核心业务逻辑，委托给ScheduleExecuteService执行</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
@Component
public class DefaultScheduleProcessor extends AbstractScheduleProcessor {

    @Autowired
    @Lazy
    private ScheduleExecuteService scheduleExecuteService;

    @Autowired
    private AllStrategyFactory strategyFactory;

    /**
     * 执行完整排程流程
     *
     * @param request 排程请求
     * @return 排程上下文
     */
    public ScheduleContext executeFullSchedule(ScheduleRequestDTO request) {
        return scheduleExecuteService.executeFullSchedule(request);
    }

    @Override
    protected void doScheduleContinue(ScheduleContext context) {
        log.info("[S4.4] 执行续作规格排产");
        
        List<SkuScheduleInfo> continueSkuList = context.getContinueSkuList();
        if (continueSkuList == null || continueSkuList.isEmpty()) {
            log.info("无续作SKU需要排产");
            return;
        }
        
        // 获取续作排产策略
        IScheduleStrategy strategy = strategyFactory.getScheduleStrategyByType(
                LhScheduleConstant.ScheduleType.CONTINUE);
        if (strategy == null) {
            log.error("未找到续作排产策略");
            return;
        }
        
        // 执行排产
        List<SkuScheduleInfo> scheduledList = strategy.schedule(context, continueSkuList);
        
        // 获取未排产列表
        List<SkuScheduleInfo> unscheduledList = strategy.getUnscheduledList(context, continueSkuList);
        
        log.info("续作排产完成，已排产: {}，未排产: {}", 
                scheduledList.size(), unscheduledList.size());
    }

    @Override
    protected void doScheduleNew(ScheduleContext context) {
        log.info("[S4.5] 执行新增规格排产");
        
        List<SkuScheduleInfo> newSkuList = context.getNewSkuList();
        if (newSkuList == null || newSkuList.isEmpty()) {
            log.info("无新增SKU需要排产");
            return;
        }
        
        // 获取新增排产策略
        IScheduleStrategy strategy = strategyFactory.getScheduleStrategyByType(
                LhScheduleConstant.ScheduleType.NEW);
        if (strategy == null) {
            log.error("未找到新增排产策略");
            return;
        }
        
        // 执行排产
        List<SkuScheduleInfo> scheduledList = strategy.schedule(context, newSkuList);
        
        // 获取未排产列表
        List<SkuScheduleInfo> unscheduledList = strategy.getUnscheduledList(context, newSkuList);
        
        log.info("新增排产完成，已排产: {}，未排产: {}", 
                scheduledList.size(), unscheduledList.size());
    }
}
