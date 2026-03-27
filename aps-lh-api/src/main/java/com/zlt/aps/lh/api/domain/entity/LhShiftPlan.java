package com.zlt.aps.lh.api.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 班次计划实体类
 *
 * @author zlt
 * @date 2026-03-23
 */
@ApiModel(value = "班次计划对象", description = "班次计划表实体对象")
@Data
@TableName(value = "T_LH_SHIFT_PLAN")
public class LhShiftPlan extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 计划日期
     */
    @ApiModelProperty(value = "计划日期", name = "planDate")
    @TableField(value = "PLAN_DATE")
    private Date planDate;

    /**
     * 分厂编号
     */
    @ApiModelProperty(value = "分厂编号", name = "factoryCode")
    @TableField(value = "FACTORY_CODE")
    private String factoryCode;

    /**
     * 班次
     */
    @ApiModelProperty(value = "班次", name = "shift")
    @TableField(value = "SHIFT")
    private String shift;

    /**
     * 班次开始时间
     */
    @ApiModelProperty(value = "班次开始时间", name = "shiftStartTime")
    @TableField(value = "SHIFT_START_TIME")
    private Date shiftStartTime;

    /**
     * 班次结束时间
     */
    @ApiModelProperty(value = "班次结束时间", name = "shiftEndTime")
    @TableField(value = "SHIFT_END_TIME")
    private Date shiftEndTime;

    /**
     * 班组长
     */
    @ApiModelProperty(value = "班组长", name = "teamLeader")
    @TableField(value = "TEAM_LEADER")
    private String teamLeader;

    /**
     * 出勤人数
     */
    @ApiModelProperty(value = "出勤人数", name = "attendanceCount")
    @TableField(value = "ATTENDANCE_COUNT")
    private Integer attendanceCount;

    /**
     * 计划状态(0-待执行,1-执行中,2-已完成)
     */
    @ApiModelProperty(value = "计划状态", name = "planStatus")
    @TableField(value = "PLAN_STATUS")
    private String planStatus;
}
