package com.zlt.aps.lh.strategy;

import com.zlt.aps.lh.api.constant.LhScheduleConstant;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;
import com.zlt.aps.lh.api.strategy.IScheduleStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 续作规格排产策略
 * 
 * <p>处理前日延续生产的SKU排产</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
@Component
public class ContinueScheduleStrategy implements IScheduleStrategy {

    @Override
    public String getStrategyCode() {
        return "CONTINUE_SCHEDULE";
    }

    @Override
    public String getStrategyName() {
        return "续作规格排产策略";
    }

    @Override
    public List<SkuScheduleInfo> schedule(ScheduleContext context, List<SkuScheduleInfo> skuList) {
        List<SkuScheduleInfo> scheduledList = new ArrayList<>();
        
        if (skuList == null || skuList.isEmpty()) {
            return scheduledList;
        }
        
        for (SkuScheduleInfo skuInfo : skuList) {
            try {
                // 1. 判断是否续作收尾
                if (isContinueEnding(context, skuInfo)) {
                    skuInfo.setSkuStatus(com.zlt.aps.lh.api.enums.SkuStatusEnum.ENDING);
                }
                
                // 2. 计算待排产量
                int pendingQty = calculatePendingQty(context, skuInfo);
                skuInfo.setPendingScheduleQty(pendingQty);
                
                // 3. 检查胎胚库存约束
                adjustByEmbryoStock(context, skuInfo);
                
                // 4. 分配到班次
                distributeToShifts(context, skuInfo);
                
                // 5. 标记已排产
                skuInfo.setScheduled(true);
                scheduledList.add(skuInfo);
                
            } catch (Exception e) {
                log.error("续作排产失败, SKU: {}", skuInfo.getMaterialCode(), e);
                skuInfo.setScheduled(false);
                skuInfo.setUnscheduledReason(LhScheduleConstant.UnscheduledReason.DATA_ABNORMAL);
            }
        }
        
        return scheduledList;
    }

    @Override
    public List<SkuScheduleInfo> getUnscheduledList(ScheduleContext context, List<SkuScheduleInfo> skuList) {
        List<SkuScheduleInfo> unscheduledList = new ArrayList<>();
        
        if (skuList != null) {
            for (SkuScheduleInfo skuInfo : skuList) {
                if (!Boolean.TRUE.equals(skuInfo.getScheduled())) {
                    unscheduledList.add(skuInfo);
                }
            }
        }
        
        return unscheduledList;
    }

    @Override
    public boolean support(String scheduleType) {
        return LhScheduleConstant.ScheduleType.CONTINUE.equals(scheduleType);
    }

    /**
     * 判断是否续作收尾
     */
    private boolean isContinueEnding(ScheduleContext context, SkuScheduleInfo skuInfo) {
        Integer surplus = skuInfo.getSulphurSurplusQty();
        if (surplus == null) {
            return false;
        }
        // TODO: 获取机台8班产能进行判断
        return surplus <= 64; // 临时值，需要根据实际产能计算
    }

    /**
     * 计算待排产量
     */
    private int calculatePendingQty(ScheduleContext context, SkuScheduleInfo skuInfo) {
        Integer surplus = skuInfo.getSulphurSurplusQty();
        if (surplus == null) {
            return 0;
        }
        return surplus;
    }

    /**
     * 根据胎胚库存调整计划量
     */
    private void adjustByEmbryoStock(ScheduleContext context, SkuScheduleInfo skuInfo) {
        // TODO: 实现胎胚库存约束逻辑
    }

    /**
     * 分配到班次
     */
    private void distributeToShifts(ScheduleContext context, SkuScheduleInfo skuInfo) {
        // TODO: 实现班次分配逻辑
    }
}
