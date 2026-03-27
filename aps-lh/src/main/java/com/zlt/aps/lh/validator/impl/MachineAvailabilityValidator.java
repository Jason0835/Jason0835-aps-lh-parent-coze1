package com.zlt.aps.lh.validator.impl;

import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.validator.AbstractValidator;
import com.zlt.aps.lh.validator.ValidateResult;
import org.springframework.stereotype.Component;

/**
 * 机台可用性校验器
 * 
 * <p>检查机台是否在启用列表中</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Component
public class MachineAvailabilityValidator extends AbstractValidator {

    @Override
    protected ValidateResult doValidate(ScheduleContext context) {
        // TODO: 实现机台可用性校验
        // 1. 遍历所有需要排产的SKU
        // 2. 检查是否有可用机台
        // 3. 检查机台是否在启用列表中
        
        return ValidateResult.success();
    }

    @Override
    public String getValidatorName() {
        return "机台可用性校验器";
    }
}
