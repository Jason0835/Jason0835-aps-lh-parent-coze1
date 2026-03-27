package com.zlt.aps.lh.validator.impl;

import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.validator.AbstractValidator;
import com.zlt.aps.lh.validator.ValidateResult;
import org.springframework.stereotype.Component;

/**
 * MES下发状态校验器
 * 
 * <p>检查MES是否已下发，已下发则禁止排程</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Component
public class MesReleaseStatusValidator extends AbstractValidator {

    @Override
    protected ValidateResult doValidate(ScheduleContext context) {
        // TODO: 实现MES下发状态检查逻辑
        // 1. 查询MES下发状态
        // 2. 如果已下发，返回失败
        
        return ValidateResult.success();
    }

    @Override
    public String getValidatorName() {
        return "MES下发状态校验器";
    }
}
