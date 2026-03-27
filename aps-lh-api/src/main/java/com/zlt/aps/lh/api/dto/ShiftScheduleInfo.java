package com.zlt.aps.lh.api.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

/**
 * 班次计划信息DTO
 * 
 * <p>封装单个SKU在某个班次的排程计划信息</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Data
public class ShiftScheduleInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 班次序号 (1-8) */
    private Integer shiftOrder;

    /** 班次类型: 1-夜班, 2-早班, 3-中班 */
    private Integer shiftType;

    /** 班次日期 */
    private Date shiftDate;

    /** 班次开始时间 */
    private Date startTime;

    /** 班次结束时间 */
    private Date endTime;

    /** 计划量 */
    private Integer planQty;

    /** 实际开始时间 (开产时间) */
    private Date actualStartTime;

    /** 实际结束时间 (收尾时间) */
    private Date actualEndTime;

    /** 是否需要首检 */
    private Boolean needFirstCheck;

    /** 是否需要换模 */
    private Boolean needMouldChange;

    /** 换模类型: 01-正规, 02-换活字块, 03-喷砂清洗, 04-干冰清洗 */
    private String mouldChangeType;

    /** 非生产时间(分钟) - 换模、首检等 */
    private Integer nonProductionMinutes;

    /** 可生产时间(分钟) */
    private Integer availableMinutes;

    /** 产能(条) */
    private Integer capacity;

    /** 备注 */
    private String remark;

    /**
     * 计算班次可用生产时间
     *
     * @param shiftHours 班次时长(小时)
     * @param sulphurTime 硫化时间(秒)
     * @return 可生产条数
     */
    public int calculateCapacity(int shiftHours, int sulphurTime) {
        if (availableMinutes == null || availableMinutes <= 0) {
            availableMinutes = shiftHours * 60;
            if (nonProductionMinutes != null && nonProductionMinutes > 0) {
                availableMinutes -= nonProductionMinutes;
            }
        }
        
        if (sulphurTime <= 0) {
            sulphurTime = 3600; // 默认1小时
        }
        
        // 计算可生产条数 = 可用时间(秒) / 硫化时间(秒)
        int availableSeconds = availableMinutes * 60;
        return availableSeconds / sulphurTime;
    }
}
