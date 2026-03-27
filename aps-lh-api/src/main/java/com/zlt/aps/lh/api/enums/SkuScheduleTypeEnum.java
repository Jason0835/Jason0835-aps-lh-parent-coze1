package com.zlt.aps.lh.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * SKU排程类型枚举
 *
 * @author zlt
 * @date 2026-03-23
 */
@Getter
@AllArgsConstructor
public enum SkuScheduleTypeEnum {

    /** 续作规格 */
    CONTINUE("01", "续作"),
    /** 新增规格 */
    NEW("02", "新增");

    private final String code;
    private final String desc;

    /**
     * 根据code获取枚举
     *
     * @param code 类型编码
     * @return 枚举对象
     */
    public static SkuScheduleTypeEnum getByCode(String code) {
        for (SkuScheduleTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
