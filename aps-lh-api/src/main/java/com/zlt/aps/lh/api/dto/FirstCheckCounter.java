package com.zlt.aps.lh.api.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 首检任务计数器
 * 
 * <p>用于统计和均衡首检任务分配</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Data
public class FirstCheckCounter implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 早班首检操作数 */
    private int morningCount = 0;

    /** 中班首检操作数 */
    private int afternoonCount = 0;

    /** 中班时间窗口开始时间(小时) */
    private int afternoonWindowStart = 14;

    /** 中班时间窗口结束时间(小时) */
    private int afternoonWindowEnd = 20;

    /** 首检时长(小时) */
    private double firstCheckDuration = 1.0;

    /** 换模时长(小时) */
    private double mouldChangeDuration = 4.0;

    public FirstCheckCounter() {
    }

    /**
     * 获取总操作数
     *
     * @return 总数
     */
    public int getTotalCount() {
        return morningCount + afternoonCount;
    }

    /**
     * 中班时间窗口是否足够容纳换模+首检
     *
     * @return true-足够, false-不足够
     */
    public boolean isAfternoonWindowAvailable() {
        double windowHours = afternoonWindowEnd - afternoonWindowStart;
        double requiredHours = mouldChangeDuration + firstCheckDuration;
        return windowHours >= requiredHours;
    }

    /**
     * 获取推荐班次(操作数少的班次优先)
     *
     * @return 班次code: 2-早班, 3-中班
     */
    public int getRecommendedShift() {
        // 中班时间窗口检查
        if (!isAfternoonWindowAvailable()) {
            return 2; // 只能安排早班
        }
        
        // 优先分配到操作数少的班次
        return morningCount <= afternoonCount ? 2 : 3;
    }

    /**
     * 早班操作数+1
     */
    public void incrementMorning() {
        morningCount++;
    }

    /**
     * 中班操作数+1
     */
    public void incrementAfternoon() {
        afternoonCount++;
    }

    /**
     * 按班次增加计数
     *
     * @param shiftCode 班次code
     */
    public void incrementByShift(int shiftCode) {
        if (shiftCode == 2) {
            incrementMorning();
        } else if (shiftCode == 3) {
            incrementAfternoon();
        }
    }

    /**
     * 重置计数器
     */
    public void reset() {
        morningCount = 0;
        afternoonCount = 0;
    }
}
