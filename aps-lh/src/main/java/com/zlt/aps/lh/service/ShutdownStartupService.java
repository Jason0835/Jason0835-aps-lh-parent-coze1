package com.zlt.aps.lh.service;

import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;

import java.util.List;

/**
 * 开停产管理服务接口
 * 
 * <p>处理开停产期间的计划调整</p>
 * <p>业务规则：</p>
 * <ul>
 *   <li>停产：在停产日前3天按比例递减（90%→80%→70%）</li>
 *   <li>开产：在开产首日，每个SKU按标准日产量的50%排产</li>
 * </ul>
 *
 * @author zlt
 * @date 2026-03-24
 */
public interface ShutdownStartupService {

    /**
     * 检查是否在停产期间
     *
     * @param context 排程上下文
     * @return true-在停产期间, false-正常
     */
    boolean isInShutdownPeriod(ScheduleContext context);

    /**
     * 检查是否在开产期间
     *
     * @param context 排程上下文
     * @return true-在开产期间, false-正常
     */
    boolean isInStartupPeriod(ScheduleContext context);

    /**
     * 获取停产期间的产能比例
     *
     * @param context 排程上下文
     * @param daysBeforeShutdown 停产前天数
     * @return 产能比例（0.0-1.0）
     */
    double getShutdownCapacityRatio(ScheduleContext context, int daysBeforeShutdown);

    /**
     * 获取开产期间的产能比例
     *
     * @param context 排程上下文
     * @return 产能比例（默认0.5）
     */
    double getStartupCapacityRatio(ScheduleContext context);

    /**
     * 调整停产期间的计划
     *
     * @param context 排程上下文
     * @param skuInfoList SKU列表
     * @return 调整后的SKU列表
     */
    List<SkuScheduleInfo> adjustPlanForShutdown(ScheduleContext context, List<SkuScheduleInfo> skuInfoList);

    /**
     * 调整开产期间的计划
     *
     * @param context 排程上下文
     * @param skuInfoList SKU列表
     * @return 调整后的SKU列表
     */
    List<SkuScheduleInfo> adjustPlanForStartup(ScheduleContext context, List<SkuScheduleInfo> skuInfoList);
}
