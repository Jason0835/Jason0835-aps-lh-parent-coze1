package com.zlt.aps.lh.validator.impl;

import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.validator.AbstractValidator;
import com.zlt.aps.lh.validator.ValidateResult;
import org.springframework.stereotype.Component;

/**
 * 模具可用性校验器
 * 
 * <p>检查SKU是否有可用模具</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Component
public class MouldAvailabilityValidator extends AbstractValidator {

    @Override
    protected ValidateResult doValidate(ScheduleContext context) {
        // TODO: 实现模具可用性校验
        // 1. 遍历所有需要排产的SKU
        // 2. 检查SKU与模具关系
        // 3. 检查模具是否可用
        
        return ValidateResult.success();
    }

    @Override
    public String getValidatorName() {
        return "模具可用性校验器";
    }
}
