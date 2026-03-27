package com.zlt.aps.lh.service.impl;

import com.zlt.aps.lh.api.domain.entity.LhParams;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;
import com.zlt.aps.lh.service.ShutdownStartupService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * 开停产管理服务实现
 * 
 * <p>处理开停产期间的计划调整</p>
 * <p>停产规则：</p>
 * <ul>
 *   <li>倒数第3天：按标准日产量90%排产</li>
 *   <li>倒数第2天：按标准日产量80%排产</li>
 *   <li>倒数第1天：按标准日产量70%排产</li>
 * </ul>
 * <p>开产规则：</p>
 * <ul>
 *   <li>开产首日：按标准日产量50%排产</li>
 * </ul>
 *
 * @author zlt
 * @date 2026-03-24
 */
@Slf4j
@Service
public class ShutdownStartupServiceImpl implements ShutdownStartupService {

    /** 停产前第3天比例 */
    private static final double RATIO_DAY_3 = 0.90;

    /** 停产前第2天比例 */
    private static final double RATIO_DAY_2 = 0.80;

    /** 停产前第1天比例 */
    private static final double RATIO_DAY_1 = 0.70;

    /** 开产首日比例 */
    private static final double STARTUP_RATIO = 0.50;

    /** 停产日期参数 */
    private static final String PARAM_SHUTDOWN_DATE = "SHUTDOWN_DATE";

    /** 开产日期参数 */
    private static final String PARAM_STARTUP_DATE = "STARTUP_DATE";

    /** 停产比例参数前缀 */
    private static final String PARAM_SHUTDOWN_RATIO_PREFIX = "SHUTDOWN_RATIO_DAY_";

    /** 开产比例参数 */
    private static final String PARAM_STARTUP_RATIO = "STARTUP_RATIO";

    @Override
    public boolean isInShutdownPeriod(ScheduleContext context) {
        Date shutdownDate = getShutdownDate(context);
        if (shutdownDate == null) {
            return false;
        }

        Date scheduleDate = context.getScheduleDate();
        if (scheduleDate == null) {
            return false;
        }

        // 检查是否在停产前3天内
        long diffDays = calculateDaysDiff(scheduleDate, shutdownDate);
        return diffDays >= 1 && diffDays <= 3;
    }

    @Override
    public boolean isInStartupPeriod(ScheduleContext context) {
        Date startupDate = getStartupDate(context);
        if (startupDate == null) {
            return false;
        }

        Date scheduleDate = context.getScheduleDate();
        if (scheduleDate == null) {
            return false;
        }

        // 检查是否是开产首日
        return isSameDay(scheduleDate, startupDate);
    }

    @Override
    public double getShutdownCapacityRatio(ScheduleContext context, int daysBeforeShutdown) {
        // 尝试从参数获取
        String paramCode = PARAM_SHUTDOWN_RATIO_PREFIX + daysBeforeShutdown;
        Double ratio = getParamDouble(context, paramCode);

        if (ratio != null) {
            return ratio;
        }

        // 使用默认值
        switch (daysBeforeShutdown) {
            case 3:
                return RATIO_DAY_3;
            case 2:
                return RATIO_DAY_2;
            case 1:
                return RATIO_DAY_1;
            default:
                return 1.0;
        }
    }

    @Override
    public double getStartupCapacityRatio(ScheduleContext context) {
        Double ratio = getParamDouble(context, PARAM_STARTUP_RATIO);
        return ratio != null ? ratio : STARTUP_RATIO;
    }

    @Override
    public List<SkuScheduleInfo> adjustPlanForShutdown(ScheduleContext context, List<SkuScheduleInfo> skuInfoList) {
        if (!isInShutdownPeriod(context)) {
            return skuInfoList;
        }

        Date shutdownDate = getShutdownDate(context);
        Date scheduleDate = context.getScheduleDate();
        int daysBefore = (int) calculateDaysDiff(scheduleDate, shutdownDate);

        double ratio = getShutdownCapacityRatio(context, daysBefore);
        log.info("[开停产] 当前处于停产前第{}天，产能比例: {}%", daysBefore, ratio * 100);

        // 调整每个SKU的计划量
        for (SkuScheduleInfo skuInfo : skuInfoList) {
            Integer dailyPlanQty = skuInfo.getDailyPlanQty();
            if (dailyPlanQty != null && dailyPlanQty > 0) {
                int adjustedQty = (int) Math.floor(dailyPlanQty * ratio);
                skuInfo.setDailyPlanQty(adjustedQty);

                // 同时调整待排产量
                Integer pendingQty = skuInfo.getPendingScheduleQty();
                if (pendingQty != null) {
                    skuInfo.setPendingScheduleQty(Math.min(pendingQty, adjustedQty));
                }

                log.debug("[开停产] SKU {} 计划量调整: {} -> {}", 
                        skuInfo.getMaterialCode(), dailyPlanQty, adjustedQty);
            }
        }

        return skuInfoList;
    }

    @Override
    public List<SkuScheduleInfo> adjustPlanForStartup(ScheduleContext context, List<SkuScheduleInfo> skuInfoList) {
        if (!isInStartupPeriod(context)) {
            return skuInfoList;
        }

        double ratio = getStartupCapacityRatio(context);
        log.info("[开停产] 当前处于开产首日，产能比例: {}%", ratio * 100);

        // 调整每个SKU的计划量
        for (SkuScheduleInfo skuInfo : skuInfoList) {
            Integer dailyPlanQty = skuInfo.getDailyPlanQty();
            if (dailyPlanQty != null && dailyPlanQty > 0) {
                int adjustedQty = (int) Math.floor(dailyPlanQty * ratio);
                skuInfo.setDailyPlanQty(adjustedQty);

                // 同时调整待排产量
                Integer pendingQty = skuInfo.getPendingScheduleQty();
                if (pendingQty != null) {
                    skuInfo.setPendingScheduleQty(Math.min(pendingQty, adjustedQty));
                }

                log.debug("[开停产] SKU {} 开产计划量调整: {} -> {}", 
                        skuInfo.getMaterialCode(), dailyPlanQty, adjustedQty);
            }
        }

        return skuInfoList;
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 获取停产日期
     */
    private Date getShutdownDate(ScheduleContext context) {
        return getParamDate(context, PARAM_SHUTDOWN_DATE);
    }

    /**
     * 获取开产日期
     */
    private Date getStartupDate(ScheduleContext context) {
        return getParamDate(context, PARAM_STARTUP_DATE);
    }

    /**
     * 计算两个日期相差天数
     */
    private long calculateDaysDiff(Date date1, Date date2) {
        if (date1 == null || date2 == null) {
            return Long.MAX_VALUE;
        }

        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(date1);
        clearTime(cal1);

        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(date2);
        clearTime(cal2);

        long diffMillis = cal2.getTimeInMillis() - cal1.getTimeInMillis();
        return diffMillis / (24 * 60 * 60 * 1000);
    }

    /**
     * 判断是否同一天
     */
    private boolean isSameDay(Date date1, Date date2) {
        if (date1 == null || date2 == null) {
            return false;
        }

        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(date1);

        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(date2);

        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR)
                && cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    /**
     * 清除时间部分
     */
    private void clearTime(Calendar cal) {
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
    }

    /**
     * 从参数获取日期
     */
    private Date getParamDate(ScheduleContext context, String paramCode) {
        String value = context.getParamValue(paramCode);
        if (value == null || value.isEmpty()) {
            return null;
        }

        try {
            // 支持多种日期格式
            java.text.SimpleDateFormat[] formats = {
                    new java.text.SimpleDateFormat("yyyy-MM-dd"),
                    new java.text.SimpleDateFormat("yyyy/MM/dd"),
                    new java.text.SimpleDateFormat("yyyyMMdd")
            };

            for (java.text.SimpleDateFormat format : formats) {
                try {
                    return format.parse(value);
                } catch (Exception ignored) {
                }
            }
        } catch (Exception e) {
            log.warn("解析日期参数失败: {} = {}", paramCode, value);
        }

        return null;
    }

    /**
     * 从参数获取Double值
     */
    private Double getParamDouble(ScheduleContext context, String paramCode) {
        String value = context.getParamValue(paramCode);
        if (value == null || value.isEmpty()) {
            return null;
        }

        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            log.warn("解析数值参数失败: {} = {}", paramCode, value);
            return null;
        }
    }
}
