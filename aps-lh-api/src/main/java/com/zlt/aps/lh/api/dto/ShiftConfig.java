package com.zlt.aps.lh.api.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 班次配置DTO
 * 
 * <p>封装排程所需的8个班次配置信息</p>
 * <p>班次顺序：T日早班、T日中班、T+1日夜班、T+1日早班、T+1日中班、T+2日夜班、T+2日早班、T+2日中班</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Data
public class ShiftConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 班次序号 (1-8) */
    private Integer shiftOrder;

    /** 班次类型: 1-夜班, 2-早班, 3-中班 */
    private Integer shiftType;

    /** 班次日期 */
    private Date shiftDate;

    /** 班次日期偏移 (相对于T日, 0=T日, 1=T+1日, 2=T+2日) */
    private Integer dateOffset;

    /** 班次开始时间 (小时) */
    private Integer startHour;

    /** 班次结束时间 (小时) */
    private Integer endHour;

    /** 班次开始时间 (完整时间戳) */
    private Date startTime;

    /** 班次结束时间 (完整时间戳) */
    private Date endTime;

    /** 是否工作日 */
    private Boolean isWorkingDay;

    /** 班次名称 */
    private String shiftName;

    /**
     * 获取班次描述
     *
     * @return 班次描述
     */
    public String getDescription() {
        String dateDesc = "";
        if (dateOffset != null) {
            switch (dateOffset) {
                case 0:
                    dateDesc = "T日";
                    break;
                case 1:
                    dateDesc = "T+1日";
                    break;
                case 2:
                    dateDesc = "T+2日";
                    break;
                default:
                    dateDesc = "T+" + dateOffset + "日";
            }
        }
        
        String typeDesc = "";
        if (shiftType != null) {
            switch (shiftType) {
                case 1:
                    typeDesc = "夜班";
                    break;
                case 2:
                    typeDesc = "早班";
                    break;
                case 3:
                    typeDesc = "中班";
                    break;
                default:
                    typeDesc = "未知班次";
            }
        }
        
        return dateDesc + typeDesc;
    }

    /**
     * 获取班次时长(小时)
     *
     * @return 班次时长
     */
    public int getShiftHours() {
        if (startHour == null || endHour == null) {
            return 8; // 默认8小时
        }
        
        // 夜班跨天处理
        if (endHour < startHour) {
            return 24 - startHour + endHour;
        }
        
        return endHour - startHour;
    }
}
