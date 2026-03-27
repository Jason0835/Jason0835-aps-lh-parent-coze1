package com.zlt.aps.lh.strategy;

import com.zlt.aps.lh.api.domain.entity.*;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;
import com.zlt.aps.lh.api.strategy.ICapacityCalculateStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * 产能计算策略实现
 * 
 * <p>实现各种产能计算逻辑</p>
 * <p>关键规则：</p>
 * <ul>
 *   <li>换模时间：含预热4小时 + 其他时间4小时 = 8小时</li>
 *   <li>首检时间：1小时</li>
 *   <li>首检条件：换模、喷砂清洗、保养、维修后需要首检；干冰清洗不需要</li>
 *   <li>班次时间：夜班22:00-6:00，早班6:00-14:00，中班14:00-22:00</li>
 * </ul>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
@Component
public class CapacityCalculateStrategyImpl implements ICapacityCalculateStrategy {

    /** 每班小时数 */
    private static final int SHIFT_HOURS = 8;

    /** 每天班次数 */
    private static final int SHIFTS_PER_DAY = 3;

    /** 换模时间（秒）- 8小时 */
    private static final int MOULD_CHANGE_SECONDS = 8 * 3600;

    /** 首检时间（秒）- 1小时 */
    private static final int FIRST_CHECK_SECONDS = 3600;

    /** 干冰清洗时间（秒）- 3小时 */
    private static final int DRY_ICE_CLEANING_SECONDS = 3 * 3600;

    /** 喷砂清洗时间（秒）- 10小时 */
    private static final int SAND_BLAST_CLEANING_SECONDS = 10 * 3600;

    /** 班次代码：夜班 */
    public static final int SHIFT_CODE_NIGHT = 1;
    /** 班次代码：早班 */
    public static final int SHIFT_CODE_MORNING = 2;
    /** 班次代码：中班 */
    public static final int SHIFT_CODE_AFTERNOON = 3;

    @Override
    public String getStrategyCode() {
        return "CAPACITY_CALCULATE";
    }

    @Override
    public String getStrategyName() {
        return "产能计算策略";
    }

    @Override
    public int calculateShiftCapacity(ScheduleContext context, SkuScheduleInfo skuInfo,
            LhMachineInfo machine, int shiftCode) {
        // 单班硫化量 = (班次时间-非生产作业时间) / 硫化时间 * 模数
        Integer sulphurTime = skuInfo.getSulphurTime();
        Integer mouldQty = skuInfo.getUseMouldQty();

        if (sulphurTime == null || sulphurTime <= 0 || mouldQty == null || mouldQty <= 0) {
            log.warn("SKU {} 硫化时间或模数无效，无法计算产能", skuInfo.getMaterialCode());
            return 0;
        }

        // 班次时间(秒)
        int shiftSeconds = SHIFT_HOURS * 3600;

        // 非生产作业时间(秒) - 如首检、换模等
        int nonProductionSeconds = getNonProductionTime(context, skuInfo, machine, shiftCode);

        // 可用时间(秒)
        int availableSeconds = shiftSeconds - nonProductionSeconds;
        if (availableSeconds <= 0) {
            log.warn("SKU {} 班次 {} 可用时间不足，无法排产", skuInfo.getMaterialCode(), shiftCode);
            return 0;
        }

        // 单班硫化量 = 可用时间 / 硫化时间 * 模数
        int capacity = (availableSeconds / sulphurTime) * mouldQty;

        return capacity;
    }

    @Override
    public int calculateAvailableTime(ScheduleContext context, LhMachineInfo machine,
            int shiftCode, Date startTime) {
        // 计算班次可用时间
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(startTime);

        // 计算班次结束时间
        int endHour = getShiftEndHour(shiftCode);
        calendar.set(Calendar.HOUR_OF_DAY, endHour);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);

        Date shiftEndTime = calendar.getTime();
        long availableMillis = shiftEndTime.getTime() - startTime.getTime();

        return (int) (availableMillis / 60000); // 转换为分钟
    }

    @Override
    public int calculateDailyCapacity(ScheduleContext context, SkuScheduleInfo skuInfo,
            LhMachineInfo machine) {
        // 日产能 = 各班产能之和
        int dailyCapacity = 0;

        for (int shiftCode = SHIFT_CODE_NIGHT; shiftCode <= SHIFTS_PER_DAY; shiftCode++) {
            dailyCapacity += calculateShiftCapacity(context, skuInfo, machine, shiftCode);
        }

        return dailyCapacity;
    }

    @Override
    public int calculateEightShiftCapacity(ScheduleContext context, SkuScheduleInfo skuInfo,
            LhMachineInfo machine) {
        // 8班产能 = 单班产能 * 8
        int shiftCapacity = calculateShiftCapacity(context, skuInfo, machine, SHIFT_CODE_MORNING);
        return shiftCapacity * 8;
    }

    @Override
    public Map<Integer, Integer> distributeToShifts(ScheduleContext context, SkuScheduleInfo skuInfo,
            LhMachineInfo machine, int totalPlanQty) {
        Map<Integer, Integer> shiftPlanMap = new LinkedHashMap<>();

        int remainingQty = totalPlanQty;

        // 按班次顺序分配：夜班->早班->中班
        int[] shiftOrder = {SHIFT_CODE_NIGHT, SHIFT_CODE_MORNING, SHIFT_CODE_AFTERNOON};

        for (int shiftCode : shiftOrder) {
            if (remainingQty <= 0) {
                break;
            }

            int shiftCapacity = calculateShiftCapacity(context, skuInfo, machine, shiftCode);
            int planQty = Math.min(remainingQty, shiftCapacity);

            shiftPlanMap.put(shiftCode, planQty);
            remainingQty -= planQty;
        }

        return shiftPlanMap;
    }

    // ==================== 首检判断逻辑 ====================

    /**
     * 判断是否需要首检
     * 
     * <p>需要首检的情况：</p>
     * <ul>
     *   <li>换模（模具下机换新模具）</li>
     *   <li>喷砂清洗（模具下机清洗）</li>
     *   <li>设备保养</li>
     *   <li>设备维修</li>
     * </ul>
     * 
     * <p>不需要首检的情况：</p>
     * <ul>
     *   <li>干冰清洗（在机清洗，不下机）</li>
     *   <li>续作（继续生产相同SKU）</li>
     * </ul>
     *
     * @param context 排程上下文
     * @param skuInfo SKU信息
     * @param machine 机台信息
     * @param shiftCode 班次代码
     * @return true-需要首检, false-不需要
     */
    public boolean needFirstCheck(ScheduleContext context, SkuScheduleInfo skuInfo,
            LhMachineInfo machine, int shiftCode) {
        // 1. 续作不需要首检
        if (skuInfo.getCurrentMachineCode() != null 
                && skuInfo.getCurrentMachineCode().equals(machine.getMachineCode())) {
            return false;
        }

        // 2. 新增SKU需要判断是否换模
        if (needMouldChange(context, skuInfo, machine, shiftCode)) {
            // 换模需要首检
            return true;
        }

        // 3. 检查设备保养计划
        if (hasMaintenancePlan(context, machine, shiftCode)) {
            return true;
        }

        // 4. 检查设备维修计划
        if (hasRepairPlan(context, machine, shiftCode)) {
            return true;
        }

        // 5. 检查是否喷砂清洗（下机清洗）
        if (hasSandBlastCleaning(context, machine, shiftCode)) {
            return true;
        }

        // 6. 换活字块不需要首检（同模具不同花纹）
        if (isChangePatternOnly(context, skuInfo, machine)) {
            return false;
        }

        return false;
    }

    /**
     * 判断是否需要换模
     * 
     * <p>换模条件：</p>
     * <ul>
     *   <li>新SKU与当前在产SKU的模具不同</li>
     *   <li>非换活字块情况（换活字块是同模具不同花纹）</li>
     * </ul>
     *
     * @param context 排程上下文
     * @param skuInfo SKU信息
     * @param machine 机台信息
     * @param shiftCode 班次代码
     * @return true-需要换模, false-不需要
     */
    public boolean needMouldChange(ScheduleContext context, SkuScheduleInfo skuInfo,
            LhMachineInfo machine, int shiftCode) {
        // 1. 续作不需要换模
        if (skuInfo.getCurrentMachineCode() != null 
                && skuInfo.getCurrentMachineCode().equals(machine.getMachineCode())) {
            return false;
        }

        // 2. 获取当前机台在产的模具
        String currentMouldCode = getCurrentMachineMouldCode(context, machine.getMachineCode());
        if (currentMouldCode == null) {
            // 机台空闲，需要新装模具
            return true;
        }

        // 3. 获取新SKU对应的模具
        MdmSkuMouldRel newMouldRel = getMouldRel(context, skuInfo.getMaterialCode());
        if (newMouldRel == null || newMouldRel.getMouldCode() == null) {
            log.warn("SKU {} 没有对应的模具信息", skuInfo.getMaterialCode());
            return true;
        }

        // 4. 判断是否为换活字块（同模具不同花纹）
        if (currentMouldCode.equals(newMouldRel.getMouldCode())) {
            // 同模具，不需要换模
            return false;
        }

        // 5. 检查是否共用模具
        if (isSharedMould(context, currentMouldCode, newMouldRel.getMouldCode())) {
            return false;
        }

        return true;
    }

    /**
     * 判断是否为换活字块（同模具不同花纹）
     */
    private boolean isChangePatternOnly(ScheduleContext context, SkuScheduleInfo skuInfo, 
            LhMachineInfo machine) {
        String currentMouldCode = getCurrentMachineMouldCode(context, machine.getMachineCode());
        if (currentMouldCode == null) {
            return false;
        }

        MdmSkuMouldRel newMouldRel = getMouldRel(context, skuInfo.getMaterialCode());
        if (newMouldRel == null) {
            return false;
        }

        // 同模具不同花纹 = 换活字块
        return currentMouldCode.equals(newMouldRel.getMouldCode());
    }

    /**
     * 检查是否有设备保养计划
     */
    private boolean hasMaintenancePlan(ScheduleContext context, LhMachineInfo machine, int shiftCode) {
        List<MdmDevMaintenancePlan> maintenanceList = context.getMaintenancePlanList();
        if (CollectionUtils.isEmpty(maintenanceList)) {
            return false;
        }

        Date scheduleDate = context.getScheduleDate();
        for (MdmDevMaintenancePlan plan : maintenanceList) {
            if (machine.getMachineCode().equals(plan.getMachineCode())) {
                if (plan.getPlanStartTime() != null && plan.getPlanEndTime() != null) {
                    // 检查保养时间是否在当前班次范围内
                    if (isInShiftTimeRange(plan.getPlanEndTime(), scheduleDate, shiftCode)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    /**
     * 检查是否有设备维修计划
     */
    private boolean hasRepairPlan(ScheduleContext context, LhMachineInfo machine, int shiftCode) {
        List<MdmDevicePlanShut> shutList = context.getDevicePlanShutList();
        if (CollectionUtils.isEmpty(shutList)) {
            return false;
        }

        Date scheduleDate = context.getScheduleDate();
        for (MdmDevicePlanShut shut : shutList) {
            if (machine.getMachineCode().equals(shut.getMachineCode())) {
                // 计划性维修类型
                if ("05".equals(shut.getMachineStopType()) || "06".equals(shut.getMachineStopType())) {
                    if (shut.getEndDate() != null) {
                        if (isInShiftTimeRange(shut.getEndDate(), scheduleDate, shiftCode)) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    /**
     * 检查是否有喷砂清洗（下机清洗需要首检）
     */
    private boolean hasSandBlastCleaning(ScheduleContext context, LhMachineInfo machine, int shiftCode) {
        List<LhCleaningPlan> cleaningList = context.getCleaningPlanList();
        if (CollectionUtils.isEmpty(cleaningList)) {
            return false;
        }

        Date scheduleDate = context.getScheduleDate();
        for (LhCleaningPlan plan : cleaningList) {
            if (machine.getMachineCode().equals(plan.getLhMachineCode())) {
                // 喷砂清洗类型（需要下机）
                if ("2".equals(plan.getPlanType()) || "喷砂清洗".equals(plan.getPlanType())) {
                    if (plan.getActualTime() != null) {
                        if (isInShiftTimeRange(plan.getActualTime(), scheduleDate, shiftCode)) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    /**
     * 检查是否为共用模具
     */
    private boolean isSharedMould(ScheduleContext context, String mouldCode1, String mouldCode2) {
        // 从模具关系中查找共用关系
        List<MdmSkuMouldRel> relList = context.getSkuMouldRelList();
        if (CollectionUtils.isEmpty(relList)) {
            return false;
        }

        String shareMouldCode1 = null;
        String shareMouldCode2 = null;

        for (MdmSkuMouldRel rel : relList) {
            if (mouldCode1.equals(rel.getMouldCode()) && "1".equals(rel.getIsSamePatterPanel())) {
                shareMouldCode1 = rel.getShareMouldCode();
            }
            if (mouldCode2.equals(rel.getMouldCode()) && "1".equals(rel.getIsSamePatterPanel())) {
                shareMouldCode2 = rel.getShareMouldCode();
            }
        }

        return shareMouldCode1 != null && shareMouldCode1.equals(shareMouldCode2);
    }

    /**
     * 判断时间是否在指定班次时间范围内
     */
    private boolean isInShiftTimeRange(Date targetTime, Date scheduleDate, int shiftCode) {
        if (targetTime == null || scheduleDate == null) {
            return false;
        }

        Calendar targetCal = Calendar.getInstance();
        targetCal.setTime(targetTime);

        Calendar scheduleCal = Calendar.getInstance();
        scheduleCal.setTime(scheduleDate);

        // 判断是否同一天
        if (targetCal.get(Calendar.YEAR) != scheduleCal.get(Calendar.YEAR)
                || targetCal.get(Calendar.DAY_OF_YEAR) != scheduleCal.get(Calendar.DAY_OF_YEAR)) {
            return false;
        }

        // 判断小时是否在班次范围内
        int hour = targetCal.get(Calendar.HOUR_OF_DAY);
        int[] shiftHours = getShiftHourRange(shiftCode);

        return hour >= shiftHours[0] && hour < shiftHours[1];
    }

    /**
     * 获取班次小时范围
     * 
     * @param shiftCode 班次代码
     * @return [开始小时, 结束小时]
     */
    private int[] getShiftHourRange(int shiftCode) {
        switch (shiftCode) {
            case SHIFT_CODE_NIGHT:
                return new int[]{22, 6}; // 夜班22:00-6:00
            case SHIFT_CODE_MORNING:
                return new int[]{6, 14}; // 早班6:00-14:00
            case SHIFT_CODE_AFTERNOON:
                return new int[]{14, 22}; // 中班14:00-22:00
            default:
                return new int[]{0, 24};
        }
    }

    /**
     * 获取非生产作业时间
     */
    private int getNonProductionTime(ScheduleContext context, SkuScheduleInfo skuInfo,
            LhMachineInfo machine, int shiftCode) {
        int nonProductionSeconds = 0;

        // 首检时间
        if (needFirstCheck(context, skuInfo, machine, shiftCode)) {
            nonProductionSeconds += FIRST_CHECK_SECONDS;
        }

        // 换模时间(含预热)
        if (needMouldChange(context, skuInfo, machine, shiftCode)) {
            nonProductionSeconds += MOULD_CHANGE_SECONDS;
        }

        return nonProductionSeconds;
    }

    /**
     * 获取班次结束时间(小时)
     */
    private int getShiftEndHour(int shiftCode) {
        switch (shiftCode) {
            case SHIFT_CODE_NIGHT:
                return 6;  // 夜班结束
            case SHIFT_CODE_MORNING:
                return 14; // 早班结束
            case SHIFT_CODE_AFTERNOON:
                return 22; // 中班结束
            default:
                return 14;
        }
    }

    /**
     * 获取当前机台在产的模具编码
     */
    private String getCurrentMachineMouldCode(ScheduleContext context, String machineCode) {
        List<MdmLhMachineOnlineInfo> onlineList = context.getMachineOnlineInfoList();
        if (!CollectionUtils.isEmpty(onlineList)) {
            for (MdmLhMachineOnlineInfo online : onlineList) {
                if (machineCode.equals(online.getMachineCode())) {
                    // TODO: 从在线信息中获取当前模具编码
                    // 需要根据实际数据结构获取
                    return null;
                }
            }
        }
        return null;
    }

    /**
     * 获取SKU模具关系
     */
    private MdmSkuMouldRel getMouldRel(ScheduleContext context, String materialCode) {
        List<MdmSkuMouldRel> relList = context.getSkuMouldRelList();
        if (!CollectionUtils.isEmpty(relList)) {
            for (MdmSkuMouldRel rel : relList) {
                if (materialCode.equals(rel.getMaterialCode())) {
                    return rel;
                }
            }
        }
        return null;
    }

    /**
     * 计算开产时间
     * 
     * <p>开产时间 = 当前机台收尾时间 + 换模时间(如需) + 首检时间(如需)</p>
     *
     * @param context 排程上下文
     * @param skuInfo SKU信息
     * @param machine 机台信息
     * @return 开产时间
     */
    public Date calculateProductionStartTime(ScheduleContext context, SkuScheduleInfo skuInfo,
            LhMachineInfo machine) {
        // 获取机台收尾时间
        Date machineEndTime = getMachineEndTime(context, machine.getMachineCode());
        if (machineEndTime == null) {
            machineEndTime = new Date(); // 默认当前时间
        }

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(machineEndTime);

        // 换模时间
        if (needMouldChange(context, skuInfo, machine, SHIFT_CODE_MORNING)) {
            calendar.add(Calendar.SECOND, MOULD_CHANGE_SECONDS);
        }

        // 首检时间
        if (needFirstCheck(context, skuInfo, machine, SHIFT_CODE_MORNING)) {
            calendar.add(Calendar.SECOND, FIRST_CHECK_SECONDS);
        }

        // 检查是否在允许换模时间段（早班6:00-中班20:00）
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        if (hour >= 20 || hour < 6) {
            // 20:00之后或6:00之前不换模，调整到早班6:00
            calendar.set(Calendar.HOUR_OF_DAY, 6);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            // 如果是第二天，加一天
            if (hour >= 20) {
                calendar.add(Calendar.DAY_OF_MONTH, 1);
            }
        }

        return calendar.getTime();
    }

    /**
     * 获取机台收尾时间
     */
    private Date getMachineEndTime(ScheduleContext context, String machineCode) {
        List<MdmLhMachineOnlineInfo> onlineList = context.getMachineOnlineInfoList();
        if (!CollectionUtils.isEmpty(onlineList)) {
            for (MdmLhMachineOnlineInfo online : onlineList) {
                if (machineCode.equals(online.getMachineCode())) {
                    if (online.getOfflineDate() != null) {
                        return online.getOfflineDate();
                    }
                    // 如果没有下线日期，根据上线日期+预估收尾时间计算
                    if (online.getOnlineDate() != null) {
                        Calendar cal = Calendar.getInstance();
                        cal.setTime(online.getOnlineDate());
                        cal.add(Calendar.HOUR, 24); // 默认24小时后收尾
                        return cal.getTime();
                    }
                }
            }
        }
        return null;
    }

    /**
     * 计算首班计划量
     * 
     * <p>首班计划量 = [(首班次结束时间 - 首班次上机时间) / 硫化时间] 向下取整 * 模数</p>
     *
     * @param context 排程上下文
     * @param skuInfo SKU信息
     * @param machine 机台信息
     * @param startTime 开产时间
     * @param shiftCode 首班次代码
     * @return 首班计划量
     */
    public int calculateFirstShiftPlanQty(ScheduleContext context, SkuScheduleInfo skuInfo,
            LhMachineInfo machine, Date startTime, int shiftCode) {
        Integer sulphurTime = skuInfo.getSulphurTime();
        Integer mouldQty = skuInfo.getUseMouldQty();

        if (sulphurTime == null || sulphurTime <= 0 || mouldQty == null || mouldQty <= 0) {
            return 4; // 默认首班4条
        }

        // 计算班次结束时间
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(startTime);
        int endHour = getShiftEndHour(shiftCode);
        calendar.set(Calendar.HOUR_OF_DAY, endHour);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        Date shiftEndTime = calendar.getTime();

        // 计算可用时间(秒)
        long availableMillis = shiftEndTime.getTime() - startTime.getTime();
        if (availableMillis <= 0) {
            return 4; // 默认首班4条
        }

        int availableSeconds = (int) (availableMillis / 1000);

        // 首班计划量 = 可用时间 / 硫化时间 * 模数
        int planQty = (availableSeconds / sulphurTime) * mouldQty;

        return Math.max(planQty, 2); // 最少2条
    }
}
