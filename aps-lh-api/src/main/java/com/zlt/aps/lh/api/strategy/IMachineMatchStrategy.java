package com.zlt.aps.lh.api.strategy;

import com.zlt.aps.lh.api.domain.entity.LhMachineInfo;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;

import java.util.List;

/**
 * 机台匹配策略接口
 * 
 * <p>定义SKU与机台匹配的核心行为</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
public interface IMachineMatchStrategy {

    /**
     * 获取策略编码
     *
     * @return 策略编码
     */
    String getStrategyCode();

    /**
     * 获取策略名称
     *
     * @return 策略名称
     */
    String getStrategyName();

    /**
     * 匹配可用机台
     *
     * @param context 排程上下文
     * @param skuInfo SKU排程信息
     * @return 可用机台列表(按优先级排序)
     */
    List<LhMachineInfo> matchAvailableMachines(ScheduleContext context, SkuScheduleInfo skuInfo);

    /**
     * 选择最优机台
     *
     * @param context 排程上下文
     * @param skuInfo SKU排程信息
     * @param candidateMachines 候选机台列表
     * @return 最优机台
     */
    LhMachineInfo selectBestMachine(ScheduleContext context, SkuScheduleInfo skuInfo, 
            List<LhMachineInfo> candidateMachines);

    /**
     * 计算机台匹配得分
     *
     * @param context 排程上下文
     * @param skuInfo SKU排程信息
     * @param machine 机台信息
     * @return 匹配得分(越高越优)
     */
    int calculateMatchScore(ScheduleContext context, SkuScheduleInfo skuInfo, LhMachineInfo machine);
}
