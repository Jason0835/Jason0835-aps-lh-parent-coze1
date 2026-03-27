package com.zlt.aps.lh.strategy;

import com.zlt.aps.lh.api.domain.entity.LhMachineInfo;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;
import com.zlt.aps.lh.api.strategy.IMachineMatchStrategy;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 机台匹配策略实现
 * 
 * <p>实现SKU与机台的匹配逻辑</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Component
public class MachineMatchStrategyImpl implements IMachineMatchStrategy {

    @Override
    public String getStrategyCode() {
        return "MACHINE_MATCH_DEFAULT";
    }

    @Override
    public String getStrategyName() {
        return "默认机台匹配策略";
    }

    @Override
    public List<LhMachineInfo> matchAvailableMachines(ScheduleContext context, SkuScheduleInfo skuInfo) {
        List<LhMachineInfo> availableMachines = new ArrayList<>();
        
        // 1. 获取所有启用的硫化机台
        List<LhMachineInfo> allMachines = context.getMachineInfoList();
        if (allMachines == null || allMachines.isEmpty()) {
            return availableMachines;
        }
        
        // 2. 过滤可用机台
        for (LhMachineInfo machine : allMachines) {
            if (isMachineAvailable(context, skuInfo, machine)) {
                availableMachines.add(machine);
            }
        }
        
        // 3. 按匹配得分排序
        final ScheduleContext ctx = context;
        final SkuScheduleInfo sku = skuInfo;
        availableMachines.sort(new Comparator<LhMachineInfo>() {
            @Override
            public int compare(LhMachineInfo m1, LhMachineInfo m2) {
                int score1 = calculateMatchScore(ctx, sku, m1);
                int score2 = calculateMatchScore(ctx, sku, m2);
                return Integer.compare(score2, score1); // 降序
            }
        });
        
        return availableMachines;
    }

    @Override
    public LhMachineInfo selectBestMachine(ScheduleContext context, SkuScheduleInfo skuInfo,
            List<LhMachineInfo> candidateMachines) {
        if (candidateMachines == null || candidateMachines.isEmpty()) {
            return null;
        }
        
        // 返回得分最高的机台
        LhMachineInfo bestMachine = candidateMachines.get(0);
        int maxScore = calculateMatchScore(context, skuInfo, bestMachine);
        
        for (int i = 1; i < candidateMachines.size(); i++) {
            LhMachineInfo machine = candidateMachines.get(i);
            int score = calculateMatchScore(context, skuInfo, machine);
            if (score > maxScore) {
                maxScore = score;
                bestMachine = machine;
            }
        }
        
        return bestMachine;
    }

    @Override
    public int calculateMatchScore(ScheduleContext context, SkuScheduleInfo skuInfo, LhMachineInfo machine) {
        int score = 0;
        
        // 1. 定点机台加分
        if (isSpecifiedMachine(context, skuInfo, machine)) {
            score += 100;
        }
        
        // 2. 相同规格加分
        if (isSameSpec(context, skuInfo, machine)) {
            score += 50;
        }
        
        // 3. 相同英寸加分
        if (isSameInch(context, skuInfo, machine)) {
            score += 30;
        }
        
        // 4. 胶囊共用性加分
        if (isCapsuleShared(context, skuInfo, machine)) {
            score += 20;
        }
        
        // 5. 收尾时间早的优先(距离当前时间越近得分越高)
        // TODO: 根据实际收尾时间计算
        
        return score;
    }

    /**
     * 检查机台是否可用
     */
    private boolean isMachineAvailable(ScheduleContext context, SkuScheduleInfo skuInfo, 
            LhMachineInfo machine) {
        // TODO: 实现机台可用性检查
        // 1. 检查机台状态
        // 2. 检查定点机台限制
        // 3. 检查模具可用性
        // 4. 检查设备停机计划
        return true;
    }

    /**
     * 是否为定点机台
     */
    private boolean isSpecifiedMachine(ScheduleContext context, SkuScheduleInfo skuInfo, 
            LhMachineInfo machine) {
        // TODO: 实现定点机台检查
        return false;
    }

    /**
     * 是否相同规格
     */
    private boolean isSameSpec(ScheduleContext context, SkuScheduleInfo skuInfo, 
            LhMachineInfo machine) {
        // TODO: 实现规格检查
        return false;
    }

    /**
     * 是否相同英寸
     */
    private boolean isSameInch(ScheduleContext context, SkuScheduleInfo skuInfo, 
            LhMachineInfo machine) {
        // TODO: 实现英寸检查
        return false;
    }

    /**
     * 胶囊是否共用
     */
    private boolean isCapsuleShared(ScheduleContext context, SkuScheduleInfo skuInfo, 
            LhMachineInfo machine) {
        // TODO: 实现胶囊共用检查
        return false;
    }
}
