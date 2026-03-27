package com.zlt.aps.lh.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 批次号生成器工具类
 * 
 * 批次号规则：LH + 年月日(yyyyMMdd) + 顺序号(4位)
 * 示例：LH202603230001
 *
 * @author zlt
 * @date 2026-03-23
 */
public class BatchNoGenerator {

    /**
     * 批次号前缀
     */
    private static final String PREFIX = "LH";

    /**
     * 日期格式
     */
    private static final String DATE_FORMAT = "yyyyMMdd";

    /**
     * 顺序号格式
     */
    private static final String SEQ_FORMAT = "%04d";

    /**
     * 当前日期
     */
    private static volatile String currentDate;

    /**
     * 顺序号计数器
     */
    private static volatile AtomicInteger sequence = new AtomicInteger(1);

    /**
     * 最大顺序号
     */
    private static final int MAX_SEQUENCE = 9999;

    /**
     * 生成批次号
     *
     * @return 批次号
     */
    public static synchronized String generate() {
        String today = formatDate(new Date(), DATE_FORMAT);
        
        // 日期变更时重置顺序号
        if (!today.equals(currentDate)) {
            currentDate = today;
            sequence = new AtomicInteger(1);
        }
        
        int seq = sequence.getAndIncrement();
        if (seq > MAX_SEQUENCE) {
            // 顺序号超过最大值，重置
            sequence = new AtomicInteger(1);
            seq = 1;
        }
        
        return PREFIX + today + String.format(SEQ_FORMAT, seq);
    }

    /**
     * 生成指定前缀的批次号
     *
     * @param prefix 前缀
     * @return 批次号
     */
    public static synchronized String generate(String prefix) {
        if (prefix == null || prefix.isEmpty()) {
            prefix = PREFIX;
        }
        
        String today = formatDate(new Date(), DATE_FORMAT);
        
        // 日期变更时重置顺序号
        if (!today.equals(currentDate)) {
            currentDate = today;
            sequence = new AtomicInteger(1);
        }
        
        int seq = sequence.getAndIncrement();
        if (seq > MAX_SEQUENCE) {
            sequence = new AtomicInteger(1);
            seq = 1;
        }
        
        return prefix + today + String.format(SEQ_FORMAT, seq);
    }

    /**
     * 格式化日期
     *
     * @param date   日期
     * @param format 格式
     * @return 格式化后的字符串
     */
    private static String formatDate(Date date, String format) {
        SimpleDateFormat sdf = new SimpleDateFormat(format);
        return sdf.format(date);
    }

    /**
     * 生成指定前缀和日期的批次号
     *
     * @param prefix 前缀
     * @param date   日期
     * @return 批次号
     */
    public static synchronized String generateBatchNo(String prefix, Date date) {
        if (prefix == null || prefix.isEmpty()) {
            prefix = "LH";
        }
        
        String dateStr = formatDate(date != null ? date : new Date(), DATE_FORMAT);
        
        int seq = sequence.getAndIncrement();
        if (seq > MAX_SEQUENCE) {
            sequence = new AtomicInteger(1);
            seq = 1;
        }
        
        return prefix + dateStr + String.format(SEQ_FORMAT, seq);
    }

    /**
     * 生成工单号
     *
     * @param prefix 前缀
     * @param date   日期
     * @param index  序号
     * @return 工单号
     */
    public static String generateOrderNo(String prefix, Date date, int index) {
        if (prefix == null || prefix.isEmpty()) {
            prefix = "GD";
        }
        
        String dateStr = formatDate(date != null ? date : new Date(), DATE_FORMAT);
        
        return prefix + dateStr + String.format(SEQ_FORMAT, index);
    }
}
