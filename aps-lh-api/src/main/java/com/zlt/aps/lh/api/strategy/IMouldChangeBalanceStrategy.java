package com.zlt.aps.lh.api.strategy;

import com.zlt.aps.lh.api.dto.MouldChangeCounter;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;

import java.util.List;

/**
 * 换模均衡策略接口
 * 
 * <p>定义换模任务均衡分配策略，控制换模次数</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
public interface IMouldChangeBalanceStrategy {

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
     * 检查是否可以换模
     *
     * @param context 排程上下文
     * @param counter 换模计数器
     * @return true-可以换模, false-已达上限
     */
    boolean canChangeMould(ScheduleContext context, MouldChangeCounter counter);

    /**
     * 分配换模任务到班次
     *
     * @param context 排程上下文
     * @param skuInfo SKU排程信息
     * @param counter 换模计数器
     * @return 分配的班次编码 (2-早班, 3-中班, 0-无法分配)
     */
    int assignToShift(ScheduleContext context, SkuScheduleInfo skuInfo, MouldChangeCounter counter);

    /**
     * 获取换模任务列表
     *
     * @param context 排程上下文
     * @return 换模任务列表
     */
    List<SkuScheduleInfo> getMouldChangeTasks(ScheduleContext context);

    /**
     * 均衡分配换模任务
     *
     * @param context 排程上下文
     * @param mouldChangeTasks 换模任务列表
     * @param counter 换模计数器
     */
    void balanceMouldChanges(ScheduleContext context, List<SkuScheduleInfo> mouldChangeTasks, 
            MouldChangeCounter counter);
}
