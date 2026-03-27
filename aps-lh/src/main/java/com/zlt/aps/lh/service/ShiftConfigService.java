package com.zlt.aps.lh.service;

import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.ShiftConfig;

import java.util.Date;
import java.util.List;

/**
 * 班次配置服务接口
 *
 * @author zlt
 * @date 2026-03-23
 */
public interface ShiftConfigService {

    /**
     * 生成排程所需的8个班次配置
     * 
     * <p>班次顺序：T日早班、T日中班、T+1日夜班、T+1日早班、T+1日中班、T+2日夜班、T+2日早班、T+2日中班</p>
     *
     * @param scheduleDate 排程日期(T+2日)
     * @param context 排程上下文
     * @return 8个班次配置列表
     */
    List<ShiftConfig> generateShiftConfigs(Date scheduleDate, ScheduleContext context);

    /**
     * 获取班次时间配置
     *
     * @param shiftType 班次类型: 1-夜班, 2-早班, 3-中班
     * @param context 排程上下文
     * @return 班次时间配置 [开始小时, 结束小时]
     */
    int[] getShiftTimeRange(int shiftType, ScheduleContext context);

    /**
     * 获取班次名称
     *
     * @param shiftType 班次类型
     * @return 班次名称
     */
    String getShiftName(int shiftType);

    /**
     * 判断指定日期是否为工作日
     *
     * @param date 日期
     * @param context 排程上下文
     * @return true-工作日, false-休息日
     */
    boolean isWorkingDay(Date date, ScheduleContext context);
}
