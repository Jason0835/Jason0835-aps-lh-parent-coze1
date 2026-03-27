package com.zlt.aps.lh.api.event;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 排程事件类型枚举
 *
 * @author zlt
 * @date 2026-03-23
 */
@Getter
@AllArgsConstructor
public enum ScheduleEventType {

    /** 排程开始 */
    SCHEDULE_START("SCHEDULE_START", "排程开始"),

    /** 排程完成 */
    SCHEDULE_COMPLETE("SCHEDULE_COMPLETE", "排程完成"),

    /** 排程失败 */
    SCHEDULE_FAILED("SCHEDULE_FAILED", "排程失败"),

    /** 前置校验完成 */
    PRE_CHECK_COMPLETE("PRE_CHECK_COMPLETE", "前置校验完成"),

    /** 数据初始化完成 */
    DATA_INIT_COMPLETE("DATA_INIT_COMPLETE", "数据初始化完成"),

    /** 续作排产完成 */
    CONTINUE_SCHEDULE_COMPLETE("CONTINUE_SCHEDULE_COMPLETE", "续作排产完成"),

    /** 新增排产完成 */
    NEW_SCHEDULE_COMPLETE("NEW_SCHEDULE_COMPLETE", "新增排产完成"),

    /** 结果保存完成 */
    RESULT_SAVE_COMPLETE("RESULT_SAVE_COMPLETE", "结果保存完成"),

    /** 发布开始 */
    PUBLISH_START("PUBLISH_START", "发布开始"),

    /** 发布完成 */
    PUBLISH_COMPLETE("PUBLISH_COMPLETE", "发布完成"),

    /** 发布失败 */
    PUBLISH_FAILED("PUBLISH_FAILED", "发布失败"),

    /** 换模计划生成 */
    MOULD_CHANGE_PLAN_GENERATED("MOULD_CHANGE_PLAN_GENERATED", "换模计划生成");

    private final String code;
    private final String desc;
}
