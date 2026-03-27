package com.zlt.aps.lh.api.strategy;

import com.zlt.aps.lh.api.dto.FirstCheckCounter;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;

import java.util.Date;
import java.util.List;

/**
 * 首检均衡策略接口
 * 
 * <p>定义首检任务均衡分配策略</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
public interface IFirstCheckBalanceStrategy {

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
     * 收集需要首检的任务
     *
     * @param context 排程上下文
     * @return 需要首检的SKU列表
     */
    List<SkuScheduleInfo> collectFirstCheckTasks(ScheduleContext context);

    /**
     * 分配首检任务到班次
     *
     * @param context 排程上下文
     * @param firstCheckTasks 首检任务列表
     * @param counter 首检计数器
     */
    void assignToShifts(ScheduleContext context, List<SkuScheduleInfo> firstCheckTasks, 
            FirstCheckCounter counter);

    /**
     * 计算首检完成时间
     *
     * @param context 排程上下文
     * @param skuInfo SKU排程信息
     * @param shiftCode 班次编码
     * @return 首检完成时间
     */
    Date calculateFirstCheckEndTime(ScheduleContext context, SkuScheduleInfo skuInfo, int shiftCode);

    /**
     * 判断中班时间窗口是否可用
     *
     * @param context 排程上下文
     * @param requiredHours 所需时间(小时)
     * @return true-可用, false-不可用
     */
    boolean isAfternoonWindowAvailable(ScheduleContext context, double requiredHours);
}
