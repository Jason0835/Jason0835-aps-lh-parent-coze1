package com.zlt.aps.lh.validator.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zlt.aps.lh.api.domain.entity.LhScheduleResult;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.mapper.LhScheduleResultMapper;
import com.zlt.aps.lh.validator.AbstractValidator;
import com.zlt.aps.lh.validator.ValidateResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * MES下发状态校验器
 * 
 * <p>检查MES是否已下发，已下发则禁止排程</p>
 * <p>业务规则：</p>
 * <ul>
 *   <li>查询是否存在已发布且未完成的排程</li>
 *   <li>如果存在，则不允许重新排程</li>
 * </ul>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
@Component
public class MesReleaseStatusValidator extends AbstractValidator {

    /** 发布状态：已发布 */
    private static final String RELEASE_STATUS_RELEASED = "1";

    /** 发布状态：未发布 */
    private static final String RELEASE_STATUS_UNRELEASED = "0";

    @Autowired
    private LhScheduleResultMapper scheduleResultMapper;

    @Override
    protected ValidateResult doValidate(ScheduleContext context) {
        log.info("开始MES下发状态校验...");

        String factoryCode = context.getFactoryCode();
        if (factoryCode == null) {
            return ValidateResult.fail("工厂编码不能为空");
        }

        try {
            // 查询是否存在已发布且未完成的排程 - 使用MyBatis-Plus QueryWrapper
            LambdaQueryWrapper<LhScheduleResult> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(LhScheduleResult::getFactoryCode, factoryCode)
                    .eq(LhScheduleResult::getIsRelease, RELEASE_STATUS_RELEASED)
                    .eq(LhScheduleResult::getIsDelete, 0);

            List<LhScheduleResult> releasedSchedules = scheduleResultMapper.selectList(queryWrapper);

            if (releasedSchedules != null && !releasedSchedules.isEmpty()) {
                // 存在已发布的排程，检查是否已完成
                for (LhScheduleResult schedule : releasedSchedules) {
                    // 检查是否所有班次都已完成
                    if (!isAllShiftsCompleted(schedule)) {
                        String errorMsg = String.format("存在已下发但未完成的排程，批次号: %s，物料: %s，机台: %s", 
                                schedule.getBatchNo(), schedule.getMaterialCode(), schedule.getLhMachineCode());
                        log.warn(errorMsg);
                        return ValidateResult.fail("MES_ALREADY_RELEASED", errorMsg);
                    }
                }
            }

            log.info("MES下发状态校验通过");
            return ValidateResult.success();

        } catch (Exception e) {
            log.error("MES下发状态校验异常", e);
            return ValidateResult.fail("MES校验异常: " + e.getMessage());
        }
    }

    /**
     * 检查是否所有班次都已完成
     */
    private boolean isAllShiftsCompleted(LhScheduleResult schedule) {
        // 检查8个班次的完成情况
        // 1班(T日早班)
        if (schedule.getClass1PlanQty() != null && schedule.getClass1PlanQty() > 0) {
            if (schedule.getClass1FinishQty() == null 
                    || schedule.getClass1FinishQty() < schedule.getClass1PlanQty()) {
                return false;
            }
        }
        // 2班(T日中班)
        if (schedule.getClass2PlanQty() != null && schedule.getClass2PlanQty() > 0) {
            if (schedule.getClass2FinishQty() == null 
                    || schedule.getClass2FinishQty() < schedule.getClass2PlanQty()) {
                return false;
            }
        }
        // 3班(T+1日夜班)
        if (schedule.getClass3PlanQty() != null && schedule.getClass3PlanQty() > 0) {
            if (schedule.getClass3FinishQty() == null 
                    || schedule.getClass3FinishQty() < schedule.getClass3PlanQty()) {
                return false;
            }
        }
        // 4班(T+1日早班)
        if (schedule.getClass4PlanQty() != null && schedule.getClass4PlanQty() > 0) {
            if (schedule.getClass4FinishQty() == null 
                    || schedule.getClass4FinishQty() < schedule.getClass4PlanQty()) {
                return false;
            }
        }
        // 5班(T+1日中班)
        if (schedule.getClass5PlanQty() != null && schedule.getClass5PlanQty() > 0) {
            if (schedule.getClass5FinishQty() == null 
                    || schedule.getClass5FinishQty() < schedule.getClass5PlanQty()) {
                return false;
            }
        }
        // 6班(T+2日夜班)
        if (schedule.getClass6PlanQty() != null && schedule.getClass6PlanQty() > 0) {
            if (schedule.getClass6FinishQty() == null 
                    || schedule.getClass6FinishQty() < schedule.getClass6PlanQty()) {
                return false;
            }
        }
        // 7班(T+2日早班)
        if (schedule.getClass7PlanQty() != null && schedule.getClass7PlanQty() > 0) {
            if (schedule.getClass7FinishQty() == null 
                    || schedule.getClass7FinishQty() < schedule.getClass7PlanQty()) {
                return false;
            }
        }
        // 8班(T+2日中班)
        if (schedule.getClass8PlanQty() != null && schedule.getClass8PlanQty() > 0) {
            if (schedule.getClass8FinishQty() == null 
                    || schedule.getClass8FinishQty() < schedule.getClass8PlanQty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public String getValidatorName() {
        return "MES下发状态校验器";
    }
}
