package com.zlt.aps.lh.validator;

import lombok.Data;

import java.io.Serializable;

/**
 * 校验结果
 *
 * @author zlt
 * @date 2026-03-23
 */
@Data
public class ValidateResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 是否成功 */
    private boolean success;

    /** 错误编码 */
    private String errorCode;

    /** 错误信息 */
    private String errorMessage;

    /** 校验器名称 */
    private String validatorName;

    public static ValidateResult success() {
        ValidateResult result = new ValidateResult();
        result.setSuccess(true);
        return result;
    }

    public static ValidateResult fail(String errorCode, String errorMessage) {
        ValidateResult result = new ValidateResult();
        result.setSuccess(false);
        result.setErrorCode(errorCode);
        result.setErrorMessage(errorMessage);
        return result;
    }

    public static ValidateResult fail(String errorMessage) {
        return fail("VALIDATE_ERROR", errorMessage);
    }
}
