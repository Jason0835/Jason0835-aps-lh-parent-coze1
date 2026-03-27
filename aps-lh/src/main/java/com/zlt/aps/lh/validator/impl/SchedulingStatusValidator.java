package com.zlt.aps.lh.validator.impl;

import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.validator.AbstractValidator;
import com.zlt.aps.lh.validator.ValidateResult;
import org.springframework.stereotype.Component;

/**
 * 排程状态校验器
 * 
 * <p>检查是否正在排程，防止重复排程</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Component
public class SchedulingStatusValidator extends AbstractValidator {

    @Override
    protected ValidateResult doValidate(ScheduleContext context) {
        // TODO: 实现排程状态检查逻辑
        // 1. 检查Redis或数据库中的排程锁
        // 2. 如果正在排程，返回失败
        
        return ValidateResult.success();
    }

    @Override
    public String getValidatorName() {
        return "排程状态校验器";
    }
}
