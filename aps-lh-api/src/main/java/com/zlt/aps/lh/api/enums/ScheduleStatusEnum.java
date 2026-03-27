package com.zlt.aps.lh.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 排程状态枚举
 *
 * @author zlt
 * @date 2026-03-23
 */
@Getter
@AllArgsConstructor
public enum ScheduleStatusEnum {

    /** 未开始 */
    NOT_STARTED("0", "未开始"),
    /** 进行中 */
    IN_PROGRESS("1", "进行中"),
    /** 已完成 */
    COMPLETED("2", "已完成"),
    /** 失败 */
    FAILED("3", "失败");

    private final String code;
    private final String desc;

    /**
     * 根据code获取枚举
     *
     * @param code 状态编码
     * @return 枚举对象
     */
    public static ScheduleStatusEnum getByCode(String code) {
        for (ScheduleStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
