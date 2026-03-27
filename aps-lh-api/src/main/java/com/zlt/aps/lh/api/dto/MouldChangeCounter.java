package com.zlt.aps.lh.api.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 换模次数计数器
 * 
 * <p>用于统计和控制当日换模次数</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Data
public class MouldChangeCounter implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 早班换模次数 */
    private int morningCount = 0;

    /** 中班换模次数 */
    private int afternoonCount = 0;

    /** 早班最大换模次数 */
    private int morningMaxCount = 8;

    /** 中班最大换模次数 */
    private int afternoonMaxCount = 7;

    /** 每日最大换模次数 */
    private int dailyMaxCount = 15;

    public MouldChangeCounter() {
    }

    public MouldChangeCounter(int morningMaxCount, int afternoonMaxCount, int dailyMaxCount) {
        this.morningMaxCount = morningMaxCount;
        this.afternoonMaxCount = afternoonMaxCount;
        this.dailyMaxCount = dailyMaxCount;
    }

    /**
     * 获取当日总换模次数
     *
     * @return 总次数
     */
    public int getTotalCount() {
        return morningCount + afternoonCount;
    }

    /**
     * 早班是否可以换模
     *
     * @return true-可以, false-不可以
     */
    public boolean canMorningChange() {
        return morningCount < morningMaxCount && getTotalCount() < dailyMaxCount;
    }

    /**
     * 中班是否可以换模
     *
     * @return true-可以, false-不可以
     */
    public boolean canAfternoonChange() {
        return afternoonCount < afternoonMaxCount && getTotalCount() < dailyMaxCount;
    }

    /**
     * 是否还能换模
     *
     * @return true-可以, false-不可以
     */
    public boolean canChange() {
        return canMorningChange() || canAfternoonChange();
    }

    /**
     * 早班换模次数+1
     */
    public void incrementMorning() {
        if (canMorningChange()) {
            morningCount++;
        }
    }

    /**
     * 中班换模次数+1
     */
    public void incrementAfternoon() {
        if (canAfternoonChange()) {
            afternoonCount++;
        }
    }

    /**
     * 获取推荐班次(换模次数少的班次优先)
     *
     * @return 班次code: 2-早班, 3-中班, 0-无法换模
     */
    public int getRecommendedShift() {
        if (!canChange()) {
            return 0;
        }
        
        // 优先分配到换模次数少的班次
        if (canMorningChange() && canAfternoonChange()) {
            return morningCount <= afternoonCount ? 2 : 3;
        }
        
        if (canMorningChange()) {
            return 2;
        }
        
        return 3;
    }

    /**
     * 重置计数器
     */
    public void reset() {
        morningCount = 0;
        afternoonCount = 0;
    }
}
