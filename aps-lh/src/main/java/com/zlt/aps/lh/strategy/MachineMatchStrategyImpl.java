package com.zlt.aps.lh.strategy;

import com.zlt.aps.lh.api.domain.entity.*;
import com.zlt.aps.lh.api.dto.MouldChangeCounter;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;
import com.zlt.aps.lh.api.strategy.IMachineMatchStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 机台匹配策略实现
 * 
 * <p>实现SKU与机台的匹配逻辑</p>
 * <p>匹配规则（按优先级）：</p>
 * <ol>
 *   <li>收尾时间±20分钟内分组</li>
 *   <li>定点机台优先</li>
 *   <li>相同规格优先</li>
 *   <li>相同英寸优先</li>
 *   <li>相近英寸优先</li>
 *   <li>胶囊共用性好优先</li>
 *   <li>胎胚共用多的优先</li>
 * </ol>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
@Component
public class MachineMatchStrategyImpl implements IMachineMatchStrategy {

    /** 收尾时间分组窗口(分钟) */
    private static final int TIME_WINDOW_MINUTES = 20;

    /** 定点机台加分权重 */
    private static final int SCORE_SPECIFIED_MACHINE = 100;

    /** 相同规格加分权重 */
    private static final int SCORE_SAME_SPEC = 50;

    /** 相同英寸加分权重 */
    private static final int SCORE_SAME_INCH = 30;

    /** 相近英寸加分权重 */
    private static final int SCORE_SIMILAR_INCH = 20;

    /** 胶囊共用加分权重 */
    private static final int SCORE_CAPSULE_SHARED = 15;

    /** 胎胚共用加分权重 */
    private static final int SCORE_EMBRYO_SHARED = 10;

    @Override
    public String getStrategyCode() {
        return "MACHINE_MATCH_DEFAULT";
    }

    @Override
    public String getStrategyName() {
        return "默认机台匹配策略";
    }

    @Override
    public List<LhMachineInfo> matchAvailableMachines(ScheduleContext context, SkuScheduleInfo skuInfo) {
        List<LhMachineInfo> availableMachines = new ArrayList<>();

        // 1. 获取所有启用的硫化机台
        List<LhMachineInfo> allMachines = context.getMachineInfoList();
        if (CollectionUtils.isEmpty(allMachines)) {
            log.warn("机台信息列表为空，无法匹配");
            return availableMachines;
        }

        // 2. 获取SKU信息
        MdmMaterialInfo materialInfo = getMaterialInfo(context, skuInfo.getMaterialCode());
        MdmSkuMouldRel mouldRel = getMouldRel(context, skuInfo.getMaterialCode());

        // 3. 过滤可用机台
        for (LhMachineInfo machine : allMachines) {
            // 检查机台状态（启用状态）
            if (!"1".equals(machine.getStatus())) {
                continue;
            }

            // 检查机台是否可用（未停机、未维保）
            if (!isMachineAvailable(context, skuInfo, machine)) {
                continue;
            }

            // 检查定点机台限制
            if (!checkSpecifyMachineConstraint(context, skuInfo, machine)) {
                continue;
            }

            // 检查寸口范围是否匹配
            if (!checkDimensionRange(machine, mouldRel)) {
                continue;
            }

            availableMachines.add(machine);
        }

        // 4. 按收尾时间±20分钟分组后，组内按匹配得分排序
        return sortByTimeWindowAndScore(context, skuInfo, availableMachines);
    }

    @Override
    public LhMachineInfo selectBestMachine(ScheduleContext context, SkuScheduleInfo skuInfo,
            List<LhMachineInfo> candidateMachines) {
        if (CollectionUtils.isEmpty(candidateMachines)) {
            return null;
        }

        // 考虑换模均衡，选择最优机台
        LhMachineInfo bestMachine = null;
        int maxScore = Integer.MIN_VALUE;

        for (LhMachineInfo machine : candidateMachines) {
            // 检查是否超出换模限制
            if (!checkMouldChangeLimit(context, machine)) {
                continue;
            }

            int score = calculateMatchScore(context, skuInfo, machine);
            if (score > maxScore) {
                maxScore = score;
                bestMachine = machine;
            }
        }

        // 如果所有机台都超出换模限制，返回第一个
        if (bestMachine == null && !candidateMachines.isEmpty()) {
            bestMachine = candidateMachines.get(0);
            log.warn("所有候选机台都已达到换模限制，选择第一个机台: {}", bestMachine.getMachineCode());
        }

        return bestMachine;
    }

    @Override
    public int calculateMatchScore(ScheduleContext context, SkuScheduleInfo skuInfo, LhMachineInfo machine) {
        int score = 0;

        // 1. 定点机台加分
        if (isSpecifiedMachine(context, skuInfo, machine)) {
            score += SCORE_SPECIFIED_MACHINE;
        }

        // 2. 相同规格加分
        if (isSameSpec(context, skuInfo, machine)) {
            score += SCORE_SAME_SPEC;
        }

        // 3. 相同英寸加分
        if (isSameInch(context, skuInfo, machine)) {
            score += SCORE_SAME_INCH;
        } else if (isSimilarInch(context, skuInfo, machine)) {
            // 4. 相近英寸加分
            score += SCORE_SIMILAR_INCH;
        }

        // 5. 胶囊共用性加分
        if (isCapsuleShared(context, skuInfo, machine)) {
            score += SCORE_CAPSULE_SHARED;
        }

        // 6. 胎胚共用加分
        score += getEmbryoSharedScore(context, skuInfo, machine);

        return score;
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 检查机台是否可用
     * 
     * @param context 排程上下文
     * @param skuInfo SKU信息
     * @param machine 机台信息
     * @return true-可用, false-不可用
     */
    private boolean isMachineAvailable(ScheduleContext context, SkuScheduleInfo skuInfo, LhMachineInfo machine) {
        // 1. 检查设备计划停机
        List<MdmDevicePlanShut> shutList = context.getDevicePlanShutList();
        if (!CollectionUtils.isEmpty(shutList)) {
            Date scheduleDate = context.getScheduleDate();
            for (MdmDevicePlanShut shut : shutList) {
                if (machine.getMachineCode().equals(shut.getMachineCode())) {
                    // 检查停机时间是否与排程日期重叠
                    if (shut.getBeginDate() != null && shut.getEndDate() != null) {
                        if (!scheduleDate.before(shut.getBeginDate()) && !scheduleDate.after(shut.getEndDate())) {
                            log.debug("机台 {} 在排程日期有停机计划: {} - {}", 
                                    machine.getMachineCode(), shut.getBeginDate(), shut.getEndDate());
                            return false;
                        }
                    }
                }
            }
        }

        // 2. 检查设备保养计划
        List<MdmDevMaintenancePlan> maintenanceList = context.getMaintenancePlanList();
        if (!CollectionUtils.isEmpty(maintenanceList)) {
            Date scheduleDate = context.getScheduleDate();
            for (MdmDevMaintenancePlan maintenance : maintenanceList) {
                if (machine.getMachineCode().equals(maintenance.getMachineCode())) {
                    // 检查保养时间是否与排程日期重叠
                    if (maintenance.getPlanStartTime() != null && maintenance.getPlanEndTime() != null) {
                        if (!scheduleDate.before(maintenance.getPlanStartTime()) 
                                && !scheduleDate.after(maintenance.getPlanEndTime())) {
                            log.debug("机台 {} 在排程日期有保养计划: {} - {}", 
                                    machine.getMachineCode(), maintenance.getPlanStartTime(), maintenance.getPlanEndTime());
                            return false;
                        }
                    }
                }
            }
        }

        // 3. 检查MES在机信息（获取当前在产SKU和收尾时间）
        List<MdmLhMachineOnlineInfo> onlineList = context.getMachineOnlineInfoList();
        if (!CollectionUtils.isEmpty(onlineList)) {
            for (MdmLhMachineOnlineInfo online : onlineList) {
                if (machine.getMachineCode().equals(online.getMachineCode())) {
                    // 检查是否已下线
                    if (online.getOfflineDate() != null && online.getOfflineDate().before(new Date())) {
                        continue; // 已下线，可以安排
                    }
                    // 在线信息已记录，后续用于计算收尾时间
                }
            }
        }

        return true;
    }

    /**
     * 检查定点机台约束
     * 如果该SKU有定点机台配置，则只能排到指定机台
     */
    private boolean checkSpecifyMachineConstraint(ScheduleContext context, SkuScheduleInfo skuInfo, 
            LhMachineInfo machine) {
        List<LhSpecifyMachine> specifyList = context.getSpecifyMachineList();
        if (CollectionUtils.isEmpty(specifyList)) {
            return true; // 无定点配置，任何机台都可以
        }

        // 查找该SKU是否有定点机台配置
        List<String> specifyMachineCodes = new ArrayList<>();
        Date now = new Date();
        for (LhSpecifyMachine specify : specifyList) {
            if (skuInfo.getMaterialCode().equals(specify.getMaterialCode()) 
                    && "1".equals(specify.getStatus())) {
                // 检查有效期
                if (specify.getStartDate() != null && now.before(specify.getStartDate())) {
                    continue;
                }
                if (specify.getEndDate() != null && now.after(specify.getEndDate())) {
                    continue;
                }
                specifyMachineCodes.add(specify.getMachineCode());
            }
        }

        // 如果有定点配置，则必须匹配
        if (!specifyMachineCodes.isEmpty()) {
            return specifyMachineCodes.contains(machine.getMachineCode());
        }

        return true;
    }

    /**
     * 检查寸口范围是否匹配
     */
    private boolean checkDimensionRange(LhMachineInfo machine, MdmSkuMouldRel mouldRel) {
        if (mouldRel == null || mouldRel.getProSize() == null) {
            return true; // 无法判断，默认通过
        }

        BigDecimal dimensionMin = machine.getDimensionMinimum();
        BigDecimal dimensionMax = machine.getDimensionMaximum();

        if (dimensionMin == null || dimensionMax == null) {
            return true; // 机台无寸口范围限制
        }

        try {
            BigDecimal proSize = new BigDecimal(mouldRel.getProSize());
            return proSize.compareTo(dimensionMin) >= 0 && proSize.compareTo(dimensionMax) <= 0;
        } catch (NumberFormatException e) {
            log.warn("寸口值转换失败: {}", mouldRel.getProSize());
            return true;
        }
    }

    /**
     * 按收尾时间±20分钟分组，组内按匹配得分排序
     */
    private List<LhMachineInfo> sortByTimeWindowAndScore(ScheduleContext context, SkuScheduleInfo skuInfo,
            List<LhMachineInfo> machines) {
        if (CollectionUtils.isEmpty(machines)) {
            return machines;
        }

        // 获取每个机台的收尾时间
        Map<String, Date> machineEndTimeMap = getMachineEndTimeMap(context);

        // 按收尾时间排序
        machines.sort((m1, m2) -> {
            Date endTime1 = machineEndTimeMap.getOrDefault(m1.getMachineCode(), new Date(Long.MAX_VALUE));
            Date endTime2 = machineEndTimeMap.getOrDefault(m2.getMachineCode(), new Date(Long.MAX_VALUE));
            return endTime1.compareTo(endTime2);
        });

        // 分组：收尾时间±20分钟内的机台分为一组
        List<List<LhMachineInfo>> groups = new ArrayList<>();
        List<LhMachineInfo> currentGroup = new ArrayList<>();
        Date groupEndTime = null;

        for (LhMachineInfo machine : machines) {
            Date endTime = machineEndTimeMap.get(machine.getMachineCode());
            if (endTime == null) {
                endTime = new Date(Long.MAX_VALUE); // 无在产任务的机台放到最后
            }

            if (groupEndTime == null) {
                // 第一个机台，开始新组
                currentGroup.add(machine);
                groupEndTime = endTime;
            } else {
                // 计算时间差（分钟）
                long diffMinutes = Math.abs(endTime.getTime() - groupEndTime.getTime()) / (60 * 1000);
                if (diffMinutes <= TIME_WINDOW_MINUTES) {
                    // 在同一时间窗口内
                    currentGroup.add(machine);
                } else {
                    // 开始新组
                    if (!currentGroup.isEmpty()) {
                        // 对当前组按匹配得分排序
                        sortByMatchScore(context, skuInfo, currentGroup);
                        groups.add(currentGroup);
                    }
                    currentGroup = new ArrayList<>();
                    currentGroup.add(machine);
                    groupEndTime = endTime;
                }
            }
        }

        // 处理最后一组
        if (!currentGroup.isEmpty()) {
            sortByMatchScore(context, skuInfo, currentGroup);
            groups.add(currentGroup);
        }

        // 合并所有组
        List<LhMachineInfo> result = new ArrayList<>();
        for (List<LhMachineInfo> group : groups) {
            result.addAll(group);
        }

        return result;
    }

    /**
     * 按匹配得分排序（降序）
     */
    private void sortByMatchScore(ScheduleContext context, SkuScheduleInfo skuInfo, List<LhMachineInfo> machines) {
        machines.sort((m1, m2) -> {
            int score1 = calculateMatchScore(context, skuInfo, m1);
            int score2 = calculateMatchScore(context, skuInfo, m2);
            return Integer.compare(score2, score1); // 降序
        });
    }

    /**
     * 获取机台收尾时间Map
     */
    private Map<String, Date> getMachineEndTimeMap(ScheduleContext context) {
        Map<String, Date> endTimeMap = new HashMap<>();

        List<MdmLhMachineOnlineInfo> onlineList = context.getMachineOnlineInfoList();
        if (!CollectionUtils.isEmpty(onlineList)) {
            for (MdmLhMachineOnlineInfo online : onlineList) {
                if (online.getMachineCode() != null) {
                    // 使用下线日期作为收尾时间，如果没有则使用上线日期+1天
                    if (online.getOfflineDate() != null) {
                        endTimeMap.put(online.getMachineCode(), online.getOfflineDate());
                    } else if (online.getOnlineDate() != null) {
                        Calendar cal = Calendar.getInstance();
                        cal.setTime(online.getOnlineDate());
                        cal.add(Calendar.DAY_OF_MONTH, 1);
                        endTimeMap.put(online.getMachineCode(), cal.getTime());
                    }
                }
            }
        }

        return endTimeMap;
    }

    /**
     * 检查是否为定点机台
     */
    private boolean isSpecifiedMachine(ScheduleContext context, SkuScheduleInfo skuInfo, LhMachineInfo machine) {
        List<LhSpecifyMachine> specifyList = context.getSpecifyMachineList();
        if (CollectionUtils.isEmpty(specifyList)) {
            return false;
        }

        Date now = new Date();
        for (LhSpecifyMachine specify : specifyList) {
            if (skuInfo.getMaterialCode().equals(specify.getMaterialCode())
                    && machine.getMachineCode().equals(specify.getMachineCode())
                    && "1".equals(specify.getStatus())) {
                // 检查有效期
                if (specify.getStartDate() != null && now.before(specify.getStartDate())) {
                    continue;
                }
                if (specify.getEndDate() != null && now.after(specify.getEndDate())) {
                    continue;
                }
                return true;
            }
        }

        return false;
    }

    /**
     * 是否相同规格（规格代号相同）
     */
    private boolean isSameSpec(ScheduleContext context, SkuScheduleInfo skuInfo, LhMachineInfo machine) {
        // 获取当前机台在产的SKU
        String currentMaterialCode = getCurrentMachineMaterial(context, machine.getMachineCode());
        if (currentMaterialCode == null) {
            return false;
        }

        // 获取两个SKU的规格代号进行比较
        String currentSpecCode = getSpecCodeByMaterial(context, currentMaterialCode);
        String targetSpecCode = skuInfo.getSpecCode();

        return currentSpecCode != null && currentSpecCode.equals(targetSpecCode);
    }

    /**
     * 是否相同英寸
     */
    private boolean isSameInch(ScheduleContext context, SkuScheduleInfo skuInfo, LhMachineInfo machine) {
        // 获取当前机台在产的SKU的英寸
        String currentMaterialCode = getCurrentMachineMaterial(context, machine.getMachineCode());
        if (currentMaterialCode == null) {
            return false;
        }

        String currentProSize = getProSizeByMaterial(context, currentMaterialCode);
        String targetProSize = skuInfo.getProSize();

        return currentProSize != null && currentProSize.equals(targetProSize);
    }

    /**
     * 是否相近英寸（英寸差在1英寸以内）
     */
    private boolean isSimilarInch(ScheduleContext context, SkuScheduleInfo skuInfo, LhMachineInfo machine) {
        String currentMaterialCode = getCurrentMachineMaterial(context, machine.getMachineCode());
        if (currentMaterialCode == null) {
            return false;
        }

        String currentProSize = getProSizeByMaterial(context, currentMaterialCode);
        String targetProSize = skuInfo.getProSize();

        if (currentProSize == null || targetProSize == null) {
            return false;
        }

        try {
            // 提取英寸数值（如 "22.5"）
            double currentInch = extractInchValue(currentProSize);
            double targetInch = extractInchValue(targetProSize);

            return Math.abs(currentInch - targetInch) <= 1.0;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 从规格描述中提取英寸值
     */
    private double extractInchValue(String proSize) {
        if (proSize == null) {
            return 0;
        }
        // 尝试直接解析数字
        try {
            return Double.parseDouble(proSize);
        } catch (NumberFormatException e) {
            // 尝试从规格字符串中提取（如 "275/70R22.5" 中的 "22.5"）
            int rIndex = proSize.toUpperCase().indexOf('R');
            if (rIndex > 0 && rIndex < proSize.length() - 1) {
                String inchStr = proSize.substring(rIndex + 1);
                try {
                    return Double.parseDouble(inchStr);
                } catch (NumberFormatException ex) {
                    return 0;
                }
            }
        }
        return 0;
    }

    /**
     * 胶囊是否共用性好
     * 检查当前机台在产SKU与新SKU的模具胶囊共用性
     */
    private boolean isCapsuleShared(ScheduleContext context, SkuScheduleInfo skuInfo, LhMachineInfo machine) {
        // 获取当前机台在产的模具信息
        String currentMaterialCode = getCurrentMachineMaterial(context, machine.getMachineCode());
        if (currentMaterialCode == null) {
            return false;
        }

        // 获取两个SKU的模具关系
        MdmSkuMouldRel currentRel = getMouldRel(context, currentMaterialCode);
        MdmSkuMouldRel targetRel = getMouldRel(context, skuInfo.getMaterialCode());

        if (currentRel == null || targetRel == null) {
            return false;
        }

        // 检查是否共用模具
        if (currentRel.getMouldCode() != null && currentRel.getMouldCode().equals(targetRel.getMouldCode())) {
            return true;
        }

        // 检查是否共用花纹/侧板块
        if ("1".equals(currentRel.getIsSamePatterPanel()) && "1".equals(targetRel.getIsSamePatterPanel())) {
            return currentRel.getShareMouldCode() != null 
                    && currentRel.getShareMouldCode().equals(targetRel.getShareMouldCode());
        }

        return false;
    }

    /**
     * 获取胎胚共用加分
     * 胎胚共用多的优先
     */
    private int getEmbryoSharedScore(ScheduleContext context, SkuScheduleInfo skuInfo, LhMachineInfo machine) {
        // 获取当前机台在产的SKU
        String currentMaterialCode = getCurrentMachineMaterial(context, machine.getMachineCode());
        if (currentMaterialCode == null) {
            return 0;
        }

        // 获取两个SKU的胎胚代码
        String currentEmbryoCode = getEmbryoCodeByMaterial(context, currentMaterialCode);
        String targetEmbryoCode = skuInfo.getEmbryoCode();

        // 胎胚相同加分
        if (currentEmbryoCode != null && currentEmbryoCode.equals(targetEmbryoCode)) {
            return SCORE_EMBRYO_SHARED;
        }

        return 0;
    }

    /**
     * 检查换模限制
     */
    private boolean checkMouldChangeLimit(ScheduleContext context, LhMachineInfo machine) {
        MouldChangeCounter counter = context.getMouldChangeCounter();
        if (counter == null) {
            return true;
        }

        // 检查日换模限制
        if (counter.getTotalCount() >= counter.getDailyMaxCount()) {
            return false;
        }

        return true;
    }

    /**
     * 获取物料信息
     */
    private MdmMaterialInfo getMaterialInfo(ScheduleContext context, String materialCode) {
        List<MdmMaterialInfo> materialList = context.getMaterialInfoList();
        if (!CollectionUtils.isEmpty(materialList)) {
            for (MdmMaterialInfo info : materialList) {
                if (materialCode.equals(info.getMaterialCode())) {
                    return info;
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
     * 获取当前机台在产的物料编码
     */
    private String getCurrentMachineMaterial(ScheduleContext context, String machineCode) {
        List<MdmLhMachineOnlineInfo> onlineList = context.getMachineOnlineInfoList();
        if (!CollectionUtils.isEmpty(onlineList)) {
            for (MdmLhMachineOnlineInfo online : onlineList) {
                if (machineCode.equals(online.getMachineCode())) {
                    // 返回当前在产的物料编码（需要从扩展信息中获取）
                    // 这里假设online对象中有materialCode字段或从其他地方获取
                    return null; // TODO: 根据实际数据结构获取
                }
            }
        }
        return null;
    }

    /**
     * 根据物料编码获取规格代号
     */
    private String getSpecCodeByMaterial(ScheduleContext context, String materialCode) {
        MdmMaterialInfo info = getMaterialInfo(context, materialCode);
        return info != null ? info.getSpecCode() : null;
    }

    /**
     * 根据物料编码获取英寸
     */
    private String getProSizeByMaterial(ScheduleContext context, String materialCode) {
        MdmMaterialInfo info = getMaterialInfo(context, materialCode);
        return info != null ? info.getProSize() : null;
    }

    /**
     * 根据物料编码获取胎胚代码
     */
    private String getEmbryoCodeByMaterial(ScheduleContext context, String materialCode) {
        MdmMaterialInfo info = getMaterialInfo(context, materialCode);
        return info != null ? info.getEmbryoCode() : null;
    }
}
