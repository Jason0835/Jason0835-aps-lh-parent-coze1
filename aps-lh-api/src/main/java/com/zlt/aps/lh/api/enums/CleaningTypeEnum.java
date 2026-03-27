package com.zlt.aps.lh.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 清洗类型枚举
 *
 * @author zlt
 * @date 2026-03-23
 */
@Getter
@AllArgsConstructor
public enum CleaningTypeEnum {

    /** 干冰清洗 */
    DRY_ICE("01", "干冰清洗"),
    /** 喷砂清洗 */
    SANDBLAST("02", "喷砂清洗");

    private final String code;
    private final String desc;

    /**
     * 根据code获取枚举
     *
     * @param code 类型编码
     * @return 枚举对象
     */
    public static CleaningTypeEnum getByCode(String code) {
        for (CleaningTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
