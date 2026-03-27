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
 * MES接口数据实体类
 *
 * @author zlt
 * @date 2026-03-23
 */
@ApiModel(value = "MES接口数据对象", description = "MES接口数据表实体对象")
@Data
@TableName(value = "T_LH_MES_INTERFACE")
public class LhMesInterface extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 接口类型(1-发送排程,2-接收反馈)
     */
    @ApiModelProperty(value = "接口类型", name = "interfaceType")
    @TableField(value = "INTERFACE_TYPE")
    private String interfaceType;

    /**
     * 批次号
     */
    @ApiModelProperty(value = "批次号", name = "batchNo")
    @TableField(value = "BATCH_NO")
    private String batchNo;

    /**
     * 请求内容
     */
    @ApiModelProperty(value = "请求内容", name = "requestContent")
    @TableField(value = "REQUEST_CONTENT")
    private String requestContent;

    /**
     * 响应内容
     */
    @ApiModelProperty(value = "响应内容", name = "responseContent")
    @TableField(value = "RESPONSE_CONTENT")
    private String responseContent;

    /**
     * 接口状态(0-待发送,1-已发送,2-发送成功,3-发送失败)
     */
    @ApiModelProperty(value = "接口状态", name = "interfaceStatus")
    @TableField(value = "INTERFACE_STATUS")
    private String interfaceStatus;

    /**
     * 发送时间
     */
    @ApiModelProperty(value = "发送时间", name = "sendTime")
    @TableField(value = "SEND_TIME")
    private Date sendTime;

    /**
     * 响应时间
     */
    @ApiModelProperty(value = "响应时间", name = "responseTime")
    @TableField(value = "RESPONSE_TIME")
    private Date responseTime;

    /**
     * 重试次数
     */
    @ApiModelProperty(value = "重试次数", name = "retryCount")
    @TableField(value = "RETRY_COUNT")
    private Integer retryCount;

    /**
     * 错误信息
     */
    @ApiModelProperty(value = "错误信息", name = "errorMsg")
    @TableField(value = "ERROR_MSG")
    private String errorMsg;
}
