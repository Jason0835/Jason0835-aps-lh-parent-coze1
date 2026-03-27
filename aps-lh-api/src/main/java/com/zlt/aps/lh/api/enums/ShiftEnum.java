package com.zlt.aps.lh.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 班次枚举
 *
 * @author zlt
 * @date 2026-03-23
 */
@Getter
@AllArgsConstructor
public enum ShiftEnum {

    /** 夜班 (22:00-06:00) */
    NIGHT(1, "夜班", 22, 0, 6, 0),
    /** 早班 (06:00-14:00) */
    MORNING(2, "早班", 6, 0, 14, 0),
    /** 中班 (14:00-22:00) */
    AFTERNOON(3, "中班", 14, 0, 22, 0);

    private final int code;
    private final String desc;
    private final int startHour;
    private final int startMinute;
    private final int endHour;
    private final int endMinute;

    /**
     * 是否允许换模
     *
     * @return true-允许, false-不允许
     */
    public boolean isAllowMouldChange() {
        return this != NIGHT;
    }

    /**
     * 获取班次时长(小时)
     *
     * @return 时长
     */
    public int getDurationHours() {
        return 8;
    }

    /**
     * 根据code获取枚举
     *
     * @param code 班次编码
     * @return 枚举对象
     */
    public static ShiftEnum getByCode(int code) {
        for (ShiftEnum shift : values()) {
            if (shift.getCode() == code) {
                return shift;
            }
        }
        return null;
    }
}
