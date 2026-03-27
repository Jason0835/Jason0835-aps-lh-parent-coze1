package com.zlt.aps.lh.api.constant;

/**
 * 硫化排程常量定义
 *
 * @author zlt
 * @date 2026-03-23
 */
public class LhScheduleConstant {

    /**
     * 排程类型
     */
    public static final class ScheduleType {
        /** 续作 */
        public static final String CONTINUE = "01";
        /** 新增 */
        public static final String NEW = "02";
    }

    /**
     * 生产状态
     */
    public static final class ProductionStatus {
        /** 未生产 */
        public static final String NOT_STARTED = "0";
        /** 生产中 */
        public static final String IN_PROGRESS = "1";
        /** 生产完成 */
        public static final String COMPLETED = "2";
    }

    /**
     * 发布状态
     */
    public static final class ReleaseStatus {
        /** 未发布 */
        public static final String NOT_RELEASED = "0";
        /** 已发布 */
        public static final String RELEASED = "1";
        /** 发布失败 */
        public static final String RELEASE_FAILED = "2";
        /** 超时发布 */
        public static final String RELEASE_TIMEOUT = "3";
        /** 待发布 */
        public static final String PENDING_RELEASE = "4";
    }

    /**
     * 数据来源
     */
    public static final class DataSource {
        /** 自动排程 */
        public static final String AUTO = "0";
        /** 插单 */
        public static final String INSERT = "1";
        /** 导入 */
        public static final String IMPORT = "2";
    }

    /**
     * 左右模标识
     */
    public static final class LeftRightMould {
        /** 左模 */
        public static final String LEFT = "L";
        /** 右模 */
        public static final String RIGHT = "R";
        /** 双模 */
        public static final String BOTH = "LR";
    }

    /**
     * 施工阶段
     */
    public static final class ConstructionStage {
        /** 无工艺 */
        public static final String NONE = "00";
        /** 试制 */
        public static final String TRIAL = "01";
        /** 量试 */
        public static final String PILOT = "02";
        /** 正式 */
        public static final String FORMAL = "03";
    }

    /**
     * 模具交替类型
     */
    public static final class ChangeMouldType {
        /** 正规 */
        public static final String NORMAL = "01";
        /** 更换活字块 */
        public static final String CHANGE_BLOCK = "02";
        /** 模具喷砂清洗 */
        public static final String SANDBLAST_CLEANING = "03";
        /** 模具干冰清洗 */
        public static final String DRYICE_CLEANING = "04";
    }

    /**
     * 是否标识
     */
    public static final class YesNo {
        /** 否 */
        public static final String NO = "0";
        /** 是 */
        public static final String YES = "1";
    }

    /**
     * 班次定义
     */
    public static final class Shift {
        /** 夜班 (22:00-06:00) */
        public static final int NIGHT = 1;
        /** 早班 (06:00-14:00) */
        public static final int MORNING = 2;
        /** 中班 (14:00-22:00) */
        public static final int AFTERNOON = 3;
    }

    /**
     * 换模约束
     */
    public static final class MouldChangeConstraint {
        /** 每日最大换模数 */
        public static final int DAILY_MAX_CHANGES = 15;
        /** 早班最大换模数 */
        public static final int MORNING_MAX_CHANGES = 8;
        /** 中班最大换模数 */
        public static final int AFTERNOON_MAX_CHANGES = 7;
        /** 换模时间(含预热) 小时 */
        public static final int CHANGE_TIME_HOURS = 4;
        /** 首检时间 小时 */
        public static final int FIRST_CHECK_TIME_HOURS = 1;
    }

    /**
     * 排程参数默认值
     */
    public static final class ScheduleParams {
        /** 默认排程天数 */
        public static final int DEFAULT_SCHEDULE_DAYS = 2;
        /** 收尾判断天数 */
        public static final int END_JUDGE_DAYS = 3;
        /** 结构收尾预测天数 */
        public static final int STRUCTURE_END_PREDICT_DAYS = 5;
        /** 设备停机阈值(小时) - 超过此值触发换机 */
        public static final int DEVICE_SHUTDOWN_THRESHOLD_HOURS = 24;
    }

    /**
     * 日志业务编码
     */
    public static final class LogBusiCode {
        /** 前置校验 */
        public static final String PRE_CHECK = "S4.1";
        /** 数据初始化 */
        public static final String DATA_INIT = "S4.2";
        /** 排程调整 */
        public static final String SCHEDULE_ADJUST = "S4.3";
        /** 续作排产 */
        public static final String CONTINUE_SCHEDULE = "S4.4";
        /** 新增排产 */
        public static final String NEW_SCHEDULE = "S4.5";
        /** 结果发布 */
        public static final String RESULT_PUBLISH = "S4.6";
        /** 换模均衡 */
        public static final String MOULD_CHANGE_BALANCE = "S4.5.17";
        /** 首检均衡 */
        public static final String FIRST_CHECK_BALANCE = "S4.5.FC";
        /** 开产时间计算 */
        public static final String PRODUCTION_START_TIME = "S4.5.18";
        /** 模具交替计划 */
        public static final String MOULD_CHANGE_PLAN = "S4.6.2";
    }

    /**
     * 未排产原因
     */
    public static final class UnscheduledReason {
        /** 无可用模具 */
        public static final String NO_AVAILABLE_MOULD = "NO_AVAILABLE_MOULD";
        /** 无可用机台 */
        public static final String NO_AVAILABLE_MACHINE = "NO_AVAILABLE_MACHINE";
        /** 换模次数超限 */
        public static final String CHANGE_MOULD_EXCEEDED = "CHANGE_MOULD_EXCEEDED";
        /** 胎胚库存不足 */
        public static final String EMBRYO_STOCK_INSUFFICIENT = "EMBRYO_STOCK_INSUFFICIENT";
        /** 设备停机 */
        public static final String DEVICE_SHUTDOWN = "DEVICE_SHUTDOWN";
        /** 数据异常 */
        public static final String DATA_ABNORMAL = "DATA_ABNORMAL";
    }

    /**
     * 批次号前缀
     */
    public static final class BatchNoPrefix {
        /** 硫化排程批次号 */
        public static final String SCHEDULE = "LHPC";
        /** 工单号 */
        public static final String ORDER = "LHGD";
        /** 模具交替工单号 */
        public static final String CHANGE_MOULD = "CHG";
    }
}
