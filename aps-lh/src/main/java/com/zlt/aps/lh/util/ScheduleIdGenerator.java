package com.zlt.aps.lh.util;

import java.util.UUID;

/**
 * ID生成器工具类
 *
 * @author zlt
 * @date 2026-03-23
 */
public class ScheduleIdGenerator {

    /**
     * 生成排程ID
     *
     * @return 排程ID
     */
    public static String generateScheduleId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 生成UUID(不带横线)
     *
     * @return UUID
     */
    public static String generateUUID() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 生成带前缀的ID
     *
     * @param prefix 前缀
     * @return ID
     */
    public static String generateId(String prefix) {
        return prefix + "_" + System.currentTimeMillis() + "_" + (int) (Math.random() * 10000);
    }
}
