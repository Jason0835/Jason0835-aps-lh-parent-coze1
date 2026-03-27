package com.zlt.aps.lh.api.strategy;

import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;

import java.util.List;

/**
 * 排产策略接口
 * 
 * <p>定义排产的核心行为，支持不同的排产策略实现</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
public interface IScheduleStrategy {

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
     * 执行排产
     *
     * @param context 排程上下文
     * @param skuList 待排产SKU列表
     * @return 排产结果 - 已排产SKU列表
     */
    List<SkuScheduleInfo> schedule(ScheduleContext context, List<SkuScheduleInfo> skuList);

    /**
     * 获取未排产SKU列表
     *
     * @param context 排程上下文
     * @param skuList 待排产SKU列表
     * @return 未排产SKU列表
     */
    List<SkuScheduleInfo> getUnscheduledList(ScheduleContext context, List<SkuScheduleInfo> skuList);

    /**
     * 是否支持该排程类型
     *
     * @param scheduleType 排程类型编码
     * @return true-支持, false-不支持
     */
    boolean support(String scheduleType);
}
