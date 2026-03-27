package com.zlt.aps.lh.service.impl;

import com.zlt.aps.lh.api.domain.entity.LhMachineInfo;
import com.zlt.aps.lh.api.domain.entity.MdmSkuMouldRel;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;
import com.zlt.aps.lh.api.enums.SkuScheduleTypeEnum;
import com.zlt.aps.lh.service.TrialProductionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * 试制量试排产服务实现
 * 
 * <p>处理试制和量试的排产业务</p>
 *
 * @author zlt
 * @date 2026-03-24
 */
@Slf4j
@Service
public class TrialProductionServiceImpl implements TrialProductionService {

    /** 单日试制/量试上限（默认值） */
    private static final int DEFAULT_DAILY_TRIAL_LIMIT = 2;

    /** 试制类型 */
    private static final String TRIAL_TYPE_TRIAL = "trial";

    /** 试制类型 */
    private static final String TRIAL_TYPE_PILOT = "pilot";

    /** 紧急类型 */
    private static final String URGENCY_URGENT = "urgent";

    /** 普通类型 */
    private static final String URGENCY_NORMAL = "normal";

    @Override
    public List<SkuScheduleInfo> getTrialProductionList(ScheduleContext context) {
        // TODO: 从数据库或接口获取试制/量试计划列表
        // 这里返回空列表，实际应该从T_LH_TRIAL_PLAN等表获取
        return new ArrayList<>();
    }

    @Override
    public boolean canScheduleTrial(ScheduleContext context, SkuScheduleInfo skuInfo) {
        TrialCheckResult result = checkPrerequisites(context, skuInfo);
        return result.isPassed();
    }

    @Override
    public TrialCheckResult checkPrerequisites(ScheduleContext context, SkuScheduleInfo skuInfo) {
        // 1. 检查是否有制造示方
        // TODO: 检查制造示方是否存在

        // 2. 检查是否有文字示方
        // TODO: 检查文字示方是否存在

        // 3. 检查是否有硫化示方
        // TODO: 检查硫化示方是否存在

        // 4. 检查SKU所属结构是否在机
        if (!isStructureOnline(context, skuInfo.getStructureName())) {
            return TrialCheckResult.fail("SKU所属结构未在机，无法安排试制/量试");
        }

        // 5. 检查SKU对应的模具是否存在
        if (!hasAvailableMould(context, skuInfo.getMaterialCode())) {
            return TrialCheckResult.fail("SKU没有对应的可用模具");
        }

        // 6. 检查是否是周日
        if (isSunday(context)) {
            return TrialCheckResult.fail("周日不安排试制/量试");
        }

        // 7. 检查结构是否在起产日
        if (isStructureStartupDay(context, skuInfo.getStructureName())) {
            return TrialCheckResult.fail("结构起产日不安排试制/量试");
        }

        // 8. 检查单日试制/量试数量限制
        int todayCount = getTodayTrialCount(context);
        int limit = getDailyTrialLimit(context);
        if (todayCount >= limit) {
            return TrialCheckResult.fail("当日试制/量试数量已达上限(" + limit + "个)");
        }

        return TrialCheckResult.pass();
    }

    @Override
    public int getTodayTrialCount(ScheduleContext context) {
        // TODO: 查询当日已安排的试制/量试数量
        // 从排程结果中统计试制/量试类型的记录数
        return 0;
    }

    @Override
    public boolean isSunday(ScheduleContext context) {
        Date scheduleDate = context.getScheduleDate();
        if (scheduleDate == null) {
            return false;
        }

        Calendar cal = Calendar.getInstance();
        cal.setTime(scheduleDate);
        return cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY;
    }

    @Override
    public boolean isStructureStartupDay(ScheduleContext context, String structureName) {
        // TODO: 检查结构是否在起产日
        // 需要从结构档案或排程历史中获取结构的起产日期
        return false;
    }

    @Override
    public ScheduleResult scheduleTrial(ScheduleContext context, SkuScheduleInfo skuInfo) {
        // 1. 校验前提条件
        TrialCheckResult checkResult = checkPrerequisites(context, skuInfo);
        if (!checkResult.isPassed()) {
            return ScheduleResult.fail(checkResult.getFailReason());
        }

        // 2. 选择合适的机台
        LhMachineInfo machine = selectMachineForTrial(context, skuInfo);
        if (machine == null) {
            return ScheduleResult.fail("没有找到合适的机台");
        }

        // 3. 安排试制/量试到白天班次（早班或中班）
        // 试制只能排在白天（7:30-15:00）
        // 量试开产日必须在白天

        // 4. 设置排程类型为新增
        skuInfo.setScheduleType(SkuScheduleTypeEnum.NEW);
        skuInfo.setMatchedMachineCode(machine.getMachineCode());

        log.info("[试制量试] SKU {} 安排成功，机台: {}", skuInfo.getMaterialCode(), machine.getMachineCode());

        return ScheduleResult.success(machine.getMachineCode());
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 检查结构是否在机
     */
    private boolean isStructureOnline(ScheduleContext context, String structureName) {
        if (structureName == null) {
            return false;
        }

        // 从续作SKU列表中查找该结构的SKU
        List<SkuScheduleInfo> continueList = context.getContinueSkuList();
        if (!CollectionUtils.isEmpty(continueList)) {
            for (SkuScheduleInfo sku : continueList) {
                if (structureName.equals(sku.getStructureName())) {
                    return true;
                }
            }
        }

        // 从MES在机信息中查找
        // TODO: 根据实际数据结构检查

        return false;
    }

    /**
     * 检查是否有可用模具
     */
    private boolean hasAvailableMould(ScheduleContext context, String materialCode) {
        if (materialCode == null) {
            return false;
        }

        List<MdmSkuMouldRel> mouldList = context.getAvailableMouldCache() != null 
                ? context.getAvailableMouldCache().get(materialCode) 
                : null;

        return !CollectionUtils.isEmpty(mouldList);
    }

    /**
     * 获取单日试制/量试上限
     */
    private int getDailyTrialLimit(ScheduleContext context) {
        String value = context.getParamValue("DAILY_TRIAL_LIMIT");
        if (value != null && !value.isEmpty()) {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                log.warn("参数DAILY_TRIAL_LIMIT配置错误: {}", value);
            }
        }
        return DEFAULT_DAILY_TRIAL_LIMIT;
    }

    /**
     * 为试制/量试选择合适的机台
     */
    private LhMachineInfo selectMachineForTrial(ScheduleContext context, SkuScheduleInfo skuInfo) {
        // 1. 如果有试制记录，优先选择之前试制用的成型机台对应的硫化机
        String previousMachine = getPreviousTrialMachine(context, skuInfo.getMaterialCode());
        if (previousMachine != null) {
            LhMachineInfo machine = findMachineByCode(context, previousMachine);
            if (machine != null) {
                return machine;
            }
        }

        // 2. 选择结构相同且在产的机台
        List<SkuScheduleInfo> continueList = context.getContinueSkuList();
        if (!CollectionUtils.isEmpty(continueList)) {
            for (SkuScheduleInfo continueSku : continueList) {
                if (skuInfo.getStructureName() != null 
                        && skuInfo.getStructureName().equals(continueSku.getStructureName())) {
                    String machineCode = continueSku.getCurrentMachineCode();
                    if (machineCode != null) {
                        LhMachineInfo machine = findMachineByCode(context, machineCode);
                        if (machine != null) {
                            return machine;
                        }
                    }
                }
            }
        }

        // 3. 选择有空余产能的机台
        // TODO: 根据机台产能情况选择

        return null;
    }

    /**
     * 获取之前试制用的机台
     */
    private String getPreviousTrialMachine(ScheduleContext context, String materialCode) {
        // TODO: 从试制记录中获取
        return null;
    }

    /**
     * 根据机台编码查找机台
     */
    private LhMachineInfo findMachineByCode(ScheduleContext context, String machineCode) {
        List<LhMachineInfo> machineList = context.getMachineInfoList();
        if (!CollectionUtils.isEmpty(machineList) && machineCode != null) {
            for (LhMachineInfo machine : machineList) {
                if (machineCode.equals(machine.getMachineCode())) {
                    return machine;
                }
            }
        }
        return null;
    }
}
