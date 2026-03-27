package com.zlt.aps.lh.validator;

import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.validator.impl.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

/**
 * 校验链构建器
 * 
 * <p>构建和管理校验链</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
@Component
public class ValidatorChain {

    @Autowired
    private MesReleaseStatusValidator mesReleaseStatusValidator;

    @Autowired
    private SchedulingStatusValidator schedulingStatusValidator;

    @Autowired
    private DataIntegrityValidator dataIntegrityValidator;

    @Autowired
    private MachineAvailabilityValidator machineAvailabilityValidator;

    @Autowired
    private MouldAvailabilityValidator mouldAvailabilityValidator;

    /** 校验链头节点 */
    private AbstractValidator headValidator;

    /** 所有校验器列表 */
    private List<AbstractValidator> validatorList = new ArrayList<>();

    /**
     * 初始化校验链
     */
    @PostConstruct
    public void init() {
        // 构建校验链
        headValidator = mesReleaseStatusValidator;
        
        mesReleaseStatusValidator.setNext(schedulingStatusValidator)
                .setNext(dataIntegrityValidator)
                .setNext(machineAvailabilityValidator)
                .setNext(mouldAvailabilityValidator);
        
        // 收集所有校验器
        validatorList.add(mesReleaseStatusValidator);
        validatorList.add(schedulingStatusValidator);
        validatorList.add(dataIntegrityValidator);
        validatorList.add(machineAvailabilityValidator);
        validatorList.add(mouldAvailabilityValidator);
        
        log.info("校验链初始化完成，共{}个校验器", validatorList.size());
    }

    /**
     * 执行校验链
     *
     * @param context 排程上下文
     * @return 校验结果
     */
    public ValidateResult validate(ScheduleContext context) {
        if (headValidator == null) {
            log.warn("校验链未初始化");
            return ValidateResult.success();
        }
        
        log.info("开始执行校验链...");
        ValidateResult result = headValidator.validate(context);
        
        if (result.isSuccess()) {
            log.info("校验链执行完成，所有校验通过");
        } else {
            log.warn("校验链执行失败，校验器: {}, 错误: {}", 
                    result.getValidatorName(), result.getErrorMessage());
        }
        
        return result;
    }

    /**
     * 获取所有校验器
     *
     * @return 校验器列表
     */
    public List<AbstractValidator> getAllValidators() {
        return validatorList;
    }
}
