package com.zlt.aps.lh.api.strategy;

import com.zlt.aps.lh.api.domain.entity.LhMachineInfo;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;

import java.util.Date;
import java.util.Map;

/**
 * 产能计算策略接口
 * 
 * <p>定义产能计算的核心行为</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
public interface ICapacityCalculateStrategy {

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
     * 计算单班硫化量
     *
     * @param context 排程上下文
     * @param skuInfo SKU排程信息
     * @param machine 机台信息
     * @param shiftCode 班次编码
     * @return 单班硫化量
     */
    int calculateShiftCapacity(ScheduleContext context, SkuScheduleInfo skuInfo, 
            LhMachineInfo machine, int shiftCode);

    /**
     * 计算班次可用时间
     *
     * @param context 排程上下文
     * @param machine 机台信息
     * @param shiftCode 班次编码
     * @param startTime 开始时间
     * @return 可用时间(分钟)
     */
    int calculateAvailableTime(ScheduleContext context, LhMachineInfo machine, 
            int shiftCode, Date startTime);

    /**
     * 计算日产能
     *
     * @param context 排程上下文
     * @param skuInfo SKU排程信息
     * @param machine 机台信息
     * @return 日产能
     */
    int calculateDailyCapacity(ScheduleContext context, SkuScheduleInfo skuInfo, LhMachineInfo machine);

    /**
     * 计算机台8班总产能
     *
     * @param context 排程上下文
     * @param skuInfo SKU排程信息
     * @param machine 机台信息
     * @return 8班总产能
     */
    int calculateEightShiftCapacity(ScheduleContext context, SkuScheduleInfo skuInfo, 
            LhMachineInfo machine);

    /**
     * 分配计划量到各班次
     *
     * @param context 排程上下文
     * @param skuInfo SKU排程信息
     * @param machine 机台信息
     * @param totalPlanQty 总计划量
     * @return 班次计划量 Map<班次code, 计划量>
     */
    Map<Integer, Integer> distributeToShifts(ScheduleContext context, SkuScheduleInfo skuInfo, 
            LhMachineInfo machine, int totalPlanQty);
}
