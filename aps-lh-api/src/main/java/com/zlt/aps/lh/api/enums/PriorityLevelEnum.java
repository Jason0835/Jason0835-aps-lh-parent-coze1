package com.zlt.aps.lh.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 优先级枚举
 *
 * @author zlt
 * @date 2026-03-23
 */
@Getter
@AllArgsConstructor
public enum PriorityLevelEnum {

    /** 高优先级 */
    HIGH("01", "高优先级"),
    /** 中优先级 */
    MEDIUM("02", "中优先级"),
    /** 周期排产 */
    CYCLE("03", "周期排产"),
    /** 搭配排产 */
    MATCH("04", "搭配排产"),
    /** 暂缓 */
    POSTPONE("05", "暂缓");

    private final String code;
    private final String desc;

    /**
     * 获取优先级排序值(值越小优先级越高)
     *
     * @return 排序值
     */
    public int getOrder() {
        return ordinal();
    }

    /**
     * 根据code获取枚举
     *
     * @param code 优先级编码
     * @return 枚举对象
     */
    public static PriorityLevelEnum getByCode(String code) {
        for (PriorityLevelEnum priority : values()) {
            if (priority.getCode().equals(code)) {
                return priority;
            }
        }
        return null;
    }
}
