package com.zlt.aps.lh.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * SKU状态枚举
 *
 * @author zlt
 * @date 2026-03-23
 */
@Getter
@AllArgsConstructor
public enum SkuStatusEnum {

    /** 常规任务 */
    NORMAL("01", "常规"),
    /** 收尾任务 */
    ENDING("02", "收尾");

    private final String code;
    private final String desc;

    /**
     * 根据code获取枚举
     *
     * @param code 状态编码
     * @return 枚举对象
     */
    public static SkuStatusEnum getByCode(String code) {
        for (SkuStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
