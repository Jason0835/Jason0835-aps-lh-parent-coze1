package com.zlt.aps.lh.service;

import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.ScheduleRequestDTO;

/**
 * 数据加载服务接口
 *
 * @author zlt
 * @date 2026-03-23
 */
public interface DataLoadService {

    /**
     * 加载排程所需的所有数据
     *
     * @param request 排程请求
     * @return 排程上下文
     */
    ScheduleContext loadScheduleData(ScheduleRequestDTO request);

    /**
     * 加载月度生产计划
     *
     * @param request 排程请求
     * @return 排程上下文
     */
    ScheduleContext loadMonthPlan(ScheduleRequestDTO request);

    /**
     * 加载机台产能信息
     *
     * @param context 排程上下文
     * @param request 排程请求
     */
    void loadMachineCapacity(ScheduleContext context, ScheduleRequestDTO request);

    /**
     * 加载模具信息
     *
     * @param context 排程上下文
     * @param request 排程请求
     */
    void loadMouldInfo(ScheduleContext context, ScheduleRequestDTO request);
}
