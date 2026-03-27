package com.zlt.aps.lh.strategy;

import com.zlt.aps.lh.api.constant.LhScheduleConstant;
import com.zlt.aps.lh.api.domain.entity.LhMachineInfo;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;
import com.zlt.aps.lh.api.strategy.IScheduleStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 新增规格排产策略
 * 
 * <p>处理新排产SKU的排产逻辑</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
@Component
public class NewScheduleStrategy implements IScheduleStrategy {

    @Autowired
    private NewScheduleStrategyHelper strategyHelper;

    @Override
    public String getStrategyCode() {
        return "NEW_SCHEDULE";
    }

    @Override
    public String getStrategyName() {
        return "新增规格排产策略";
    }

    @Override
    public List<SkuScheduleInfo> schedule(ScheduleContext context, List<SkuScheduleInfo> skuList) {
        List<SkuScheduleInfo> scheduledList = new ArrayList<>();
        
        if (skuList == null || skuList.isEmpty()) {
            return scheduledList;
        }
        
        // 1. 按优先级排序
        List<SkuScheduleInfo> sortedList = strategyHelper.sortByPriority(context, skuList);
        
        for (SkuScheduleInfo skuInfo : sortedList) {
            try {
                // 2. 检查换模能力
                if (!strategyHelper.checkMouldChangeCapacity(context, skuInfo)) {
                    skuInfo.setScheduled(false);
                    skuInfo.setUnscheduledReason(LhScheduleConstant.UnscheduledReason.CHANGE_MOULD_EXCEEDED);
                    continue;
                }
                
                // 3. 匹配可用机台
                List<LhMachineInfo> candidateMachines = strategyHelper.matchAvailableMachines(context, skuInfo);
                if (candidateMachines.isEmpty()) {
                    skuInfo.setScheduled(false);
                    skuInfo.setUnscheduledReason(LhScheduleConstant.UnscheduledReason.NO_AVAILABLE_MACHINE);
                    continue;
                }
                
                // 4. 选择最优机台
                LhMachineInfo bestMachine = strategyHelper.selectBestMachine(context, skuInfo, candidateMachines);
                skuInfo.setMatchedMachineCode(bestMachine.getLhMachineCode());
                
                // 5. 计算开产时间
                strategyHelper.calculateProductionStartTime(context, skuInfo, bestMachine);
                
                // 6. 分配计划量到班次
                strategyHelper.distributeToShifts(context, skuInfo, bestMachine);
                
                // 7. 首检均衡处理
                strategyHelper.balanceFirstCheck(context, skuInfo);
                
                // 8. 标记已排产
                skuInfo.setScheduled(true);
                scheduledList.add(skuInfo);
                
            } catch (Exception e) {
                log.error("新增排产失败, SKU: {}", skuInfo.getMaterialCode(), e);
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
        return LhScheduleConstant.ScheduleType.NEW.equals(scheduleType);
    }
}
