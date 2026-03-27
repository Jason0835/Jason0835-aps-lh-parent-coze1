package com.zlt.aps.lh.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 模具交替类型枚举
 *
 * @author zlt
 * @date 2026-03-23
 */
@Getter
@AllArgsConstructor
public enum MouldChangeTypeEnum {

    /** 正规换模 */
    NORMAL("01", "正规换模"),
    /** 更换活字块 */
    CHANGE_BLOCK("02", "更换活字块"),
    /** 模具喷砂清洗 */
    SANDBLAST_CLEANING("03", "模具喷砂清洗"),
    /** 模具干冰清洗 */
    DRYICE_CLEANING("04", "模具干冰清洗");

    private final String code;
    private final String desc;

    /**
     * 是否需要首检
     *
     * @return true-需要首检, false-不需要首检
     */
    public boolean needFirstCheck() {
        return this == NORMAL || this == CHANGE_BLOCK;
    }

    /**
     * 是否纳入换模次数统计
     *
     * @return true-纳入统计, false-不纳入统计
     */
    public boolean isCountInChangeLimit() {
        return this == NORMAL || this == SANDBLAST_CLEANING;
    }

    /**
     * 根据code获取枚举
     *
     * @param code 类型编码
     * @return 枚举对象
     */
    public static MouldChangeTypeEnum getByCode(String code) {
        for (MouldChangeTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
