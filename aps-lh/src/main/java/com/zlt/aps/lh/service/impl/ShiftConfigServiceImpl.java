package com.zlt.aps.lh.service.impl;

import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.ShiftConfig;
import com.zlt.aps.lh.api.domain.entity.MdmWorkCalendar;
import com.zlt.aps.lh.service.LhParamsService;
import com.zlt.aps.lh.service.ShiftConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 班次配置服务实现类
 *
 * <p>班次顺序：T日早班、T日中班、T+1日夜班、T+1日早班、T+1日中班、T+2日夜班、T+2日早班、T+2日中班</p>
 * <p>班次时间(可配置)：</p>
 * <ul>
 *   <li>夜班: 22:00-06:00</li>
 *   <li>早班: 06:00-14:00</li>
 *   <li>中班: 14:00-22:00</li>
 * </ul>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
@Service
public class ShiftConfigServiceImpl implements ShiftConfigService {

    @Autowired
    private LhParamsService paramsService;

    /** 夜班开始时间(小时) */
    private static final int NIGHT_START_HOUR = 22;
    /** 夜班结束时间(小时) */
    private static final int NIGHT_END_HOUR = 6;
    /** 早班开始时间(小时) */
    private static final int MORNING_START_HOUR = 6;
    /** 早班结束时间(小时) */
    private static final int MORNING_END_HOUR = 14;
    /** 中班开始时间(小时) */
    private static final int AFTERNOON_START_HOUR = 14;
    /** 中班结束时间(小时) */
    private static final int AFTERNOON_END_HOUR = 22;

    @Override
    public List<ShiftConfig> generateShiftConfigs(Date scheduleDate, ScheduleContext context) {
        List<ShiftConfig> configs = new ArrayList<>();
        
        // scheduleDate是T+2日，需要推算T日
        Calendar cal = Calendar.getInstance();
        cal.setTime(scheduleDate);
        cal.add(Calendar.DAY_OF_MONTH, -2); // 回到T日
        Date tDate = cal.getTime();
        
        // 班次配置顺序：T日早班、T日中班、T+1日夜班、T+1日早班、T+1日中班、T+2日夜班、T+2日早班、T+2日中班
        int[][] shiftPattern = {
            {0, 2},  // T日早班
            {0, 3},  // T日中班
            {1, 1},  // T+1日夜班
            {1, 2},  // T+1日早班
            {1, 3},  // T+1日中班
            {2, 1},  // T+2日夜班
            {2, 2},  // T+2日早班
            {2, 3}   // T+2日中班
        };
        
        for (int i = 0; i < shiftPattern.length; i++) {
            int dateOffset = shiftPattern[i][0];
            int shiftType = shiftPattern[i][1];
            
            cal.setTime(tDate);
            cal.add(Calendar.DAY_OF_MONTH, dateOffset);
            Date shiftDate = cal.getTime();
            
            ShiftConfig config = createShiftConfig(i + 1, shiftType, shiftDate, dateOffset, context);
            configs.add(config);
        }
        
        log.info("生成班次配置完成，共{}个班次", configs.size());
        return configs;
    }

    @Override
    public int[] getShiftTimeRange(int shiftType, ScheduleContext context) {
        // 尝试从参数获取配置值
        String startParam = "SHIFT_" + shiftType + "_START";
        String endParam = "SHIFT_" + shiftType + "_END";
        
        int[] defaultRange;
        switch (shiftType) {
            case 1: // 夜班
                defaultRange = new int[]{NIGHT_START_HOUR, NIGHT_END_HOUR};
                break;
            case 2: // 早班
                defaultRange = new int[]{MORNING_START_HOUR, MORNING_END_HOUR};
                break;
            case 3: // 中班
                defaultRange = new int[]{AFTERNOON_START_HOUR, AFTERNOON_END_HOUR};
                break;
            default:
                defaultRange = new int[]{0, 8};
        }
        
        // 从参数服务获取配置值（如果有）
        try {
            String startValue = context.getParamValue(startParam);
            String endValue = context.getParamValue(endParam);
            
            if (startValue != null && !startValue.isEmpty()) {
                defaultRange[0] = Integer.parseInt(startValue);
            }
            if (endValue != null && !endValue.isEmpty()) {
                defaultRange[1] = Integer.parseInt(endValue);
            }
        } catch (Exception e) {
            log.warn("获取班次时间配置失败，使用默认值: {}", e.getMessage());
        }
        
        return defaultRange;
    }

    @Override
    public String getShiftName(int shiftType) {
        switch (shiftType) {
            case 1:
                return "夜班";
            case 2:
                return "早班";
            case 3:
                return "中班";
            default:
                return "未知班次";
        }
    }

    @Override
    public boolean isWorkingDay(Date date, ScheduleContext context) {
        if (context == null || context.getWorkCalendarList() == null || context.getWorkCalendarList().isEmpty()) {
            // 默认周一到周五为工作日
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);
            int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
            return dayOfWeek != Calendar.SATURDAY && dayOfWeek != Calendar.SUNDAY;
        }
        
        // 从工作日历查询
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String dateStr = sdf.format(date);
        
        for (MdmWorkCalendar calendar : context.getWorkCalendarList()) {
            if (calendar.getProductionDate() != null) {
                String calDateStr = sdf.format(calendar.getProductionDate());
                if (dateStr.equals(calDateStr)) {
                    // 根据工作日历字段判断是否工作日
                    return "1".equals(calendar.getDayFlag()) || "Y".equalsIgnoreCase(calendar.getDayFlag());
                }
            }
        }
        
        // 默认为工作日
        return true;
    }

    /**
     * 创建单个班次配置
     *
     * @param shiftOrder 班次序号
     * @param shiftType 班次类型
     * @param shiftDate 班次日期
     * @param dateOffset 日期偏移
     * @param context 排程上下文
     * @return 班次配置
     */
    private ShiftConfig createShiftConfig(int shiftOrder, int shiftType, Date shiftDate, 
            int dateOffset, ScheduleContext context) {
        ShiftConfig config = new ShiftConfig();
        config.setShiftOrder(shiftOrder);
        config.setShiftType(shiftType);
        config.setShiftDate(shiftDate);
        config.setDateOffset(dateOffset);
        config.setShiftName(getShiftName(shiftType));
        
        // 获取班次时间范围
        int[] timeRange = getShiftTimeRange(shiftType, context);
        config.setStartHour(timeRange[0]);
        config.setEndHour(timeRange[1]);
        
        // 计算完整时间戳
        Calendar cal = Calendar.getInstance();
        cal.setTime(shiftDate);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        
        // 设置开始时间
        if (shiftType == 1) { // 夜班从当天22:00开始
            cal.set(Calendar.HOUR_OF_DAY, timeRange[0]);
        } else {
            cal.set(Calendar.HOUR_OF_DAY, timeRange[0]);
        }
        config.setStartTime(cal.getTime());
        
        // 设置结束时间
        if (shiftType == 1) { // 夜班到次日6:00结束
            cal.add(Calendar.DAY_OF_MONTH, 1);
            cal.set(Calendar.HOUR_OF_DAY, timeRange[1]);
        } else {
            cal.set(Calendar.HOUR_OF_DAY, timeRange[1]);
        }
        config.setEndTime(cal.getTime());
        
        // 判断是否工作日
        config.setIsWorkingDay(isWorkingDay(shiftDate, context));
        
        return config;
    }
}
