package com.zlt.aps.lh.decorator;

import com.zlt.aps.lh.api.dto.ScheduleContext;

/**
 * 可日志记录接口
 * 
 * <p>定义支持日志增强的操作接口</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
public interface ScheduleLoggable {

    /**
     * 执行操作
     *
     * @param context 排程上下文
     * @return 执行结果
     */
    Object execute(ScheduleContext context);

    /**
     * 获取操作名称
     *
     * @return 操作名称
     */
    String getOperationName();

    /**
     * 获取业务编码
     *
     * @return 业务编码
     */
    String getBusinessCode();
}
