package com.zlt.aps.lh.strategy;

import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;
import com.zlt.aps.lh.api.strategy.IPriorityStrategy;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * SKU排产优先级策略实现
 * 
 * <p>实现SKU排序逻辑</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Component
public class PriorityStrategyImpl implements IPriorityStrategy {

    @Override
    public String getStrategyCode() {
        return "PRIORITY_DEFAULT";
    }

    @Override
    public String getStrategyName() {
        return "默认优先级策略";
    }

    @Override
    public List<SkuScheduleInfo> sortByPriority(ScheduleContext context, List<SkuScheduleInfo> skuList) {
        if (skuList == null || skuList.isEmpty()) {
            return Collections.emptyList();
        }
        
        final PriorityStrategyImpl strategy = this;
        final ScheduleContext ctx = context;
        skuList.sort(new Comparator<SkuScheduleInfo>() {
            @Override
            public int compare(SkuScheduleInfo s1, SkuScheduleInfo s2) {
                return strategy.compare(ctx, s1, s2);
            }
        });
        
        return skuList;
    }

    @Override
    public int calculatePriorityScore(ScheduleContext context, SkuScheduleInfo skuInfo) {
        int score = 100;
        
        // 1. 优先级基础得分
        if (skuInfo.getPriority() != null) {
            score -= skuInfo.getPriority().getOrder() * 10;
        }
        
        // 2. 有发货锁定的加分
        if (Boolean.TRUE.equals(skuInfo.getHasDeliveryLock())) {
            score += 50;
        }
        
        // 3. 延误时间加分(延误越久越优先)
        if (skuInfo.getDelayDays() != null && skuInfo.getDelayDays() > 0) {
            score += skuInfo.getDelayDays() * 5;
        }
        
        // 4. 收尾SKU加分(尽快完成)
        if (skuInfo.getSkuStatus() == com.zlt.aps.lh.api.enums.SkuStatusEnum.ENDING) {
            score += 20;
        }
        
        return score;
    }

    @Override
    public int compare(ScheduleContext context, SkuScheduleInfo sku1, SkuScheduleInfo sku2) {
        // 优先级1: 有发货锁定的优先
        int lockCompare = Boolean.compare(
                Boolean.TRUE.equals(sku2.getHasDeliveryLock()),
                Boolean.TRUE.equals(sku1.getHasDeliveryLock())
        );
        if (lockCompare != 0) {
            return lockCompare;
        }
        
        // 优先级2: 延误越久越优先
        int delay1 = sku1.getDelayDays() != null ? sku1.getDelayDays() : 0;
        int delay2 = sku2.getDelayDays() != null ? sku2.getDelayDays() : 0;
        if (delay1 != delay2) {
            return Integer.compare(delay2, delay1);
        }
        
        // 优先级3: 未来5天结构要收尾的优先
        // TODO: 需要获取结构收尾信息
        
        // 优先级4: 按供应链优先级排序
        int priority1 = sku1.getPriority() != null ? sku1.getPriority().getOrder() : 100;
        int priority2 = sku2.getPriority() != null ? sku2.getPriority().getOrder() : 100;
        
        return Integer.compare(priority1, priority2);
    }
}
