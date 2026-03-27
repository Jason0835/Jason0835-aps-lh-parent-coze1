package com.zlt.aps.lh.api.strategy;

import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;

import java.util.List;

/**
 * SKU排产优先级策略接口
 * 
 * <p>定义SKU排产顺序的排序策略</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
public interface IPriorityStrategy {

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
     * 对SKU列表进行优先级排序
     *
     * @param context 排程上下文
     * @param skuList SKU列表
     * @return 排序后的SKU列表
     */
    List<SkuScheduleInfo> sortByPriority(ScheduleContext context, List<SkuScheduleInfo> skuList);

    /**
     * 计算SKU优先级得分
     *
     * @param context 排程上下文
     * @param skuInfo SKU排程信息
     * @return 优先级得分(越高越优先)
     */
    int calculatePriorityScore(ScheduleContext context, SkuScheduleInfo skuInfo);

    /**
     * 比较两个SKU的优先级
     *
     * @param context 排程上下文
     * @param sku1 SKU1
     * @param sku2 SKU2
     * @return 负数-sku1优先, 正数-sku2优先, 0-相同
     */
    int compare(ScheduleContext context, SkuScheduleInfo sku1, SkuScheduleInfo sku2);
}
