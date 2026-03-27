package com.zlt.aps.lh.strategy;

import com.zlt.aps.lh.api.domain.entity.LhMachineInfo;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

/**
 * 新增规格排产策略辅助类
 * 
 * <p>抽取新增排产策略的复杂逻辑，保持策略类简洁</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Component
public class NewScheduleStrategyHelper {

    /**
     * 按优先级排序SKU列表
     *
     * @param context 排程上下文
     * @param skuList SKU列表
     * @return 排序后的列表
     */
    public List<SkuScheduleInfo> sortByPriority(ScheduleContext context, List<SkuScheduleInfo> skuList) {
        if (skuList == null || skuList.isEmpty()) {
            return Collections.emptyList();
        }
        
        skuList.sort(new Comparator<SkuScheduleInfo>() {
            @Override
            public int compare(SkuScheduleInfo s1, SkuScheduleInfo s2) {
                // 优先级1: 有发货锁定的优先
                int lockCompare = Boolean.compare(
                        Boolean.TRUE.equals(s2.getHasDeliveryLock()),
                        Boolean.TRUE.equals(s1.getHasDeliveryLock())
                );
                if (lockCompare != 0) {
                    return lockCompare;
                }
                
                // 优先级2: 延误越久越优先
                int delayCompare = Integer.compare(
                        s2.getDelayDays() != null ? s2.getDelayDays() : 0,
                        s1.getDelayDays() != null ? s1.getDelayDays() : 0
                );
                if (delayCompare != 0) {
                    return delayCompare;
                }
                
                // 优先级3: 按优先级排序值
                return Integer.compare(s1.getPriorityOrder(), s2.getPriorityOrder());
            }
        });
        
        return skuList;
    }

    /**
     * 检查换模能力
     *
     * @param context 排程上下文
     * @param skuInfo SKU信息
     * @return true-可以换模, false-不可换模
     */
    public boolean checkMouldChangeCapacity(ScheduleContext context, SkuScheduleInfo skuInfo) {
        // 如果是续作，不需要换模
        if (Boolean.TRUE.equals(skuInfo.getScheduled())) {
            return true;
        }
        
        // 检查换模计数器
        if (context.getMouldChangeCounter() == null) {
            return true;
        }
        
        return context.getMouldChangeCounter().canChange();
    }

    /**
     * 匹配可用机台
     *
     * @param context 排程上下文
     * @param skuInfo SKU信息
     * @return 可用机台列表
     */
    public List<LhMachineInfo> matchAvailableMachines(ScheduleContext context, SkuScheduleInfo skuInfo) {
        // TODO: 实现机台匹配逻辑
        // 1. 根据SKU获取定点机台
        // 2. 过滤可用机台
        // 3. 检查模具可用性
        // 4. 按匹配度排序
        return Collections.emptyList();
    }

    /**
     * 选择最优机台
     *
     * @param context 排程上下文
     * @param skuInfo SKU信息
     * @param candidateMachines 候选机台
     * @return 最优机台
     */
    public LhMachineInfo selectBestMachine(ScheduleContext context, SkuScheduleInfo skuInfo,
            List<LhMachineInfo> candidateMachines) {
        if (candidateMachines == null || candidateMachines.isEmpty()) {
            return null;
        }
        
        // TODO: 实现最优机台选择逻辑
        // 考虑因素：收尾时间、规格相同、英寸相同、胶囊共用性等
        return candidateMachines.get(0);
    }

    /**
     * 计算开产时间
     *
     * @param context 排程上下文
     * @param skuInfo SKU信息
     * @param machine 机台信息
     */
    public void calculateProductionStartTime(ScheduleContext context, SkuScheduleInfo skuInfo,
            LhMachineInfo machine) {
        // TODO: 实现开产时间计算
        // 考虑因素：前规格收尾时间、换模时间、首检时间、设备停机时间等
        skuInfo.setProductionStartTime(new Date());
    }

    /**
     * 分配计划量到班次
     *
     * @param context 排程上下文
     * @param skuInfo SKU信息
     * @param machine 机台信息
     */
    public void distributeToShifts(ScheduleContext context, SkuScheduleInfo skuInfo,
            LhMachineInfo machine) {
        // TODO: 实现班次分配逻辑
    }

    /**
     * 首检均衡处理
     *
     * @param context 排程上下文
     * @param skuInfo SKU信息
     */
    public void balanceFirstCheck(ScheduleContext context, SkuScheduleInfo skuInfo) {
        // TODO: 实现首检均衡逻辑
    }
}
