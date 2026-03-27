package com.zlt.aps.lh.validator;

import com.zlt.aps.lh.api.dto.ScheduleContext;

/**
 * 校验处理器抽象类
 * 
 * <p>责任链模式 - 定义校验链的处理器基类</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
public abstract class AbstractValidator {

    /** 下一个校验器 */
    protected AbstractValidator nextValidator;

    /**
     * 设置下一个校验器
     *
     * @param validator 下一个校验器
     * @return 下一个校验器
     */
    public AbstractValidator setNext(AbstractValidator validator) {
        this.nextValidator = validator;
        return validator;
    }

    /**
     * 执行校验
     *
     * @param context 排程上下文
     * @return 校验结果
     */
    public ValidateResult validate(ScheduleContext context) {
        // 执行当前校验
        ValidateResult result = doValidate(context);
        
        // 如果校验失败，直接返回
        if (!result.isSuccess()) {
            return result;
        }
        
        // 如果有下一个校验器，继续执行
        if (nextValidator != null) {
            return nextValidator.validate(context);
        }
        
        // 所有校验通过
        return ValidateResult.success();
    }

    /**
     * 具体校验逻辑（子类实现）
     *
     * @param context 排程上下文
     * @return 校验结果
     */
    protected abstract ValidateResult doValidate(ScheduleContext context);

    /**
     * 获取校验器名称
     *
     * @return 校验器名称
     */
    public abstract String getValidatorName();
}
