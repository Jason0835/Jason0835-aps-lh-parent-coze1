package com.zlt.aps.lh.api.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 排程状态响应对象
 *
 * @author zlt
 * @date 2026-03-23
 */
@ApiModel(value = "排程状态响应对象", description = "排程状态响应对象")
@Data
public class LhScheduleStatusVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 排程ID
     */
    @ApiModelProperty(value = "排程ID", name = "scheduleId")
    private String scheduleId;

    /**
     * 排程状态(0-待发布,1-已发布,2-已取消,3-执行中,4-已完成)
     */
    @ApiModelProperty(value = "排程状态", name = "scheduleStatus")
    private String scheduleStatus;

    /**
     * 排程状态描述
     */
    @ApiModelProperty(value = "排程状态描述", name = "scheduleStatusDesc")
    private String scheduleStatusDesc;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间", name = "createTime")
    private Date createTime;

    /**
     * 发布时间
     */
    @ApiModelProperty(value = "发布时间", name = "publishTime")
    private Date publishTime;

    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人", name = "createBy")
    private String createBy;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注", name = "remark")
    private String remark;
}
