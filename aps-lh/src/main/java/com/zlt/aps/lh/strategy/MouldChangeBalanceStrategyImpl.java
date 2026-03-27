package com.zlt.aps.lh.strategy;

import com.zlt.aps.lh.api.dto.MouldChangeCounter;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;
import com.zlt.aps.lh.api.strategy.IMouldChangeBalanceStrategy;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 换模均衡策略实现
 * 
 * <p>实现换模次数控制和均衡分配</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Component
public class MouldChangeBalanceStrategyImpl implements IMouldChangeBalanceStrategy {

    @Override
    public String getStrategyCode() {
        return "MOULD_CHANGE_BALANCE";
    }

    @Override
    public String getStrategyName() {
        return "换模均衡策略";
    }

    @Override
    public boolean canChangeMould(ScheduleContext context, MouldChangeCounter counter) {
        if (counter == null) {
            return true;
        }
        return counter.canChange();
    }

    @Override
    public int assignToShift(ScheduleContext context, SkuScheduleInfo skuInfo, MouldChangeCounter counter) {
        if (!canChangeMould(context, counter)) {
            return 0;
        }
        
        // 获取推荐班次(换模次数少的班次优先)
        int recommendedShift = counter.getRecommendedShift();
        
        // 更新计数器
        if (recommendedShift == 2) {
            counter.incrementMorning();
        } else if (recommendedShift == 3) {
            counter.incrementAfternoon();
        }
        
        return recommendedShift;
    }

    @Override
    public List<SkuScheduleInfo> getMouldChangeTasks(ScheduleContext context) {
        List<SkuScheduleInfo> mouldChangeTasks = new ArrayList<>();
        
        // 收集需要换模的SKU
        List<SkuScheduleInfo> newSkuList = context.getNewSkuList();
        if (newSkuList != null) {
            for (SkuScheduleInfo skuInfo : newSkuList) {
                if (needMouldChange(context, skuInfo)) {
                    mouldChangeTasks.add(skuInfo);
                }
            }
        }
        
        return mouldChangeTasks;
    }

    @Override
    public void balanceMouldChanges(ScheduleContext context, List<SkuScheduleInfo> mouldChangeTasks,
            MouldChangeCounter counter) {
        if (mouldChangeTasks == null || mouldChangeTasks.isEmpty()) {
            return;
        }
        
        for (SkuScheduleInfo skuInfo : mouldChangeTasks) {
            int shiftCode = assignToShift(context, skuInfo, counter);
            
            if (shiftCode == 0) {
                // 无法分配换模，标记为未排产
                skuInfo.setScheduled(false);
                skuInfo.setUnscheduledReason("CHANGE_MOULD_EXCEEDED");
            }
        }
    }

    /**
     * 判断是否需要换模
     */
    private boolean needMouldChange(ScheduleContext context, SkuScheduleInfo skuInfo) {
        // 新增排产的SKU需要换模
        if (!Boolean.TRUE.equals(skuInfo.getScheduled())) {
            return true;
        }
        
        return false;
    }
}
