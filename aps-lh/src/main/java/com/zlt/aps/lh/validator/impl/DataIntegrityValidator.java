package com.zlt.aps.lh.validator.impl;

import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.validator.AbstractValidator;
import com.zlt.aps.lh.validator.ValidateResult;
import org.springframework.stereotype.Component;

/**
 * 数据完整性校验器
 * 
 * <p>检查排程所需数据是否完整加载</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Component
public class DataIntegrityValidator extends AbstractValidator {

    @Override
    protected ValidateResult doValidate(ScheduleContext context) {
        // 校验月生产计划
        if (context.getMonthPlanList() == null || context.getMonthPlanList().isEmpty()) {
            return ValidateResult.fail("月生产计划数据为空");
        }
        
        // 校验工作日历
        if (context.getWorkCalendarList() == null || context.getWorkCalendarList().isEmpty()) {
            return ValidateResult.fail("工作日历数据为空");
        }
        
        // 校验硫化参数
        if (context.getLhParams() == null) {
            return ValidateResult.fail("硫化参数配置为空");
        }
        
        // 校验机台信息
        if (context.getMachineInfoList() == null || context.getMachineInfoList().isEmpty()) {
            return ValidateResult.fail("硫化机台信息为空");
        }
        
        return ValidateResult.success();
    }

    @Override
    public String getValidatorName() {
        return "数据完整性校验器";
    }
}
