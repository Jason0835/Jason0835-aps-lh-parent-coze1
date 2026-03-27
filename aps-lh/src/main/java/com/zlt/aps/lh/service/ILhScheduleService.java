package com.zlt.aps.lh.service;

import com.zlt.aps.lh.api.domain.entity.LhScheduleResult;
import com.zlt.aps.lh.api.dto.ScheduleContext;

import java.util.Date;
import java.util.List;

/**
 * 硫化排程服务接口
 *
 * @author zlt
 * @date 2026-03-23
 */
public interface ILhScheduleService {

    /**
     * 执行硫化排程
     *
     * @param scheduleDate 排程日期
     * @return 排程上下文
     */
    ScheduleContext executeSchedule(Date scheduleDate);

    /**
     * 执行硫化排程（指定工厂）
     *
     * @param factoryCode 工厂编码
     * @param scheduleDate 排程日期
     * @return 排程上下文
     */
    ScheduleContext executeSchedule(String factoryCode, Date scheduleDate);

    /**
     * 获取排程结果
     *
     * @param batchNo 批次号
     * @return 排程结果列表
     */
    List<LhScheduleResult> getScheduleResult(String batchNo);

    /**
     * 发布排程结果
     *
     * @param batchNo 批次号
     * @return 发布是否成功
     */
    boolean publishScheduleResult(String batchNo);

    /**
     * 取消排程
     *
     * @param batchNo 批次号
     * @return 取消是否成功
     */
    boolean cancelSchedule(String batchNo);

    /**
     * 获取排程状态
     *
     * @param batchNo 批次号
     * @return 状态编码
     */
    String getScheduleStatus(String batchNo);
}
