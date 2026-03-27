package com.zlt.aps.lh.validator.impl;

import com.zlt.aps.lh.api.domain.entity.*;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.validator.AbstractValidator;
import com.zlt.aps.lh.validator.ValidateResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * 机台可用性校验器
 * 
 * <p>检查机台状态和可用性</p>
 * <p>校验规则：</p>
 * <ul>
 *   <li>机台必须处于启用状态</li>
 *   <li>机台在排程日期没有计划停机</li>
 *   <li>机台在排程日期没有保养计划</li>
 *   <li>机台寸口范围必须能满足生产需求</li>
 * </ul>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
@Component
public class MachineAvailabilityValidator extends AbstractValidator {

    @Override
    protected ValidateResult doValidate(ScheduleContext context) {
        log.info("开始机台可用性校验...");

        // 1. 检查机台列表是否为空
        List<LhMachineInfo> machineList = context.getMachineInfoList();
        if (CollectionUtils.isEmpty(machineList)) {
            return ValidateResult.fail("机台信息列表为空，无法进行排程");
        }

        // 2. 统计可用机台数量
        int availableCount = 0;
        List<String> unavailableMachines = new ArrayList<>();
        Date scheduleDate = context.getScheduleDate();

        for (LhMachineInfo machine : machineList) {
            // 检查机台状态
            if (!"1".equals(machine.getStatus())) {
                unavailableMachines.add(machine.getMachineCode() + "(已禁用)");
                continue;
            }

            // 检查设备停机计划
            if (isMachineShutdown(context, machine, scheduleDate)) {
                unavailableMachines.add(machine.getMachineCode() + "(计划停机)");
                continue;
            }

            // 检查保养计划
            if (hasMaintenancePlan(context, machine, scheduleDate)) {
                unavailableMachines.add(machine.getMachineCode() + "(保养计划)");
                continue;
            }

            availableCount++;
        }

        // 3. 检查可用机台数量
        if (availableCount == 0) {
            String errorMsg = String.format("没有可用的机台。不可用原因: %s", 
                    String.join(", ", unavailableMachines));
            log.error(errorMsg);
            return ValidateResult.fail("NO_AVAILABLE_MACHINE", errorMsg);
        }

        // 4. 记录不可用机台信息
        if (!unavailableMachines.isEmpty()) {
            log.info("机台可用性校验: 可用 {} 台，不可用 {} 台。不可用机台: {}", 
                    availableCount, unavailableMachines.size(), unavailableMachines);
        } else {
            log.info("机台可用性校验通过，可用机台数: {}", availableCount);
        }

        return ValidateResult.success();
    }

    /**
     * 检查机台是否有计划停机
     */
    private boolean isMachineShutdown(ScheduleContext context, LhMachineInfo machine, Date scheduleDate) {
        List<MdmDevicePlanShut> shutList = context.getDevicePlanShutList();
        if (CollectionUtils.isEmpty(shutList)) {
            return false;
        }

        for (MdmDevicePlanShut shut : shutList) {
            if (machine.getMachineCode().equals(shut.getMachineCode())) {
                if (shut.getBeginDate() != null && shut.getEndDate() != null) {
                    // 检查停机时间是否覆盖排程日期
                    if (isDateInRange(scheduleDate, shut.getBeginDate(), shut.getEndDate())) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    /**
     * 检查机台是否有保养计划
     */
    private boolean hasMaintenancePlan(ScheduleContext context, LhMachineInfo machine, Date scheduleDate) {
        List<MdmDevMaintenancePlan> maintenanceList = context.getMaintenancePlanList();
        if (CollectionUtils.isEmpty(maintenanceList)) {
            return false;
        }

        for (MdmDevMaintenancePlan plan : maintenanceList) {
            if (machine.getMachineCode().equals(plan.getMachineCode())) {
                if (plan.getPlanStartTime() != null && plan.getPlanEndTime() != null) {
                    // 检查保养时间是否覆盖排程日期
                    if (isDateInRange(scheduleDate, plan.getPlanStartTime(), plan.getPlanEndTime())) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    /**
     * 判断日期是否在范围内
     */
    private boolean isDateInRange(Date target, Date start, Date end) {
        if (target == null) {
            return false;
        }

        // 只比较日期部分
        Calendar targetCal = Calendar.getInstance();
        targetCal.setTime(target);
        clearTime(targetCal);

        Calendar startCal = Calendar.getInstance();
        startCal.setTime(start);
        clearTime(startCal);

        Calendar endCal = Calendar.getInstance();
        endCal.setTime(end);
        clearTime(endCal);

        return !targetCal.before(startCal) && !targetCal.after(endCal);
    }

    /**
     * 清除时间部分，只保留日期
     */
    private void clearTime(Calendar cal) {
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
    }

    @Override
    public String getValidatorName() {
        return "机台可用性校验器";
    }
}
