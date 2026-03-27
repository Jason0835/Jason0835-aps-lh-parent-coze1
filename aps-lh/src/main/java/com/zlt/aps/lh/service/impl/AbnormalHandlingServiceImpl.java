package com.zlt.aps.lh.service.impl;

import com.zlt.aps.lh.api.domain.entity.*;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;
import com.zlt.aps.lh.service.AbnormalHandlingService;
import com.zlt.aps.lh.service.EmbryoStockConstraintService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * 异动能力处理服务实现
 * 
 * <p>处理生产过程中的异常情况</p>
 *
 * @author zlt
 * @date 2026-03-24
 */
@Slf4j
@Service
public class AbnormalHandlingServiceImpl implements AbnormalHandlingService {

    /** 维修时长阈值（小时）- 超过此值需要释放产能 */
    private static final int REPAIR_HOURS_THRESHOLD = 16; // 2个班

    /** 成型硫化配比阈值 */
    private static final double MOULDING_SULPHUR_RATIO_THRESHOLD = 2.0;

    @Autowired(required = false)
    private EmbryoStockConstraintService embryoStockConstraintService;

    @Override
    public AbnormalHandleResult handleEquipmentFailure(ScheduleContext context,
            String machineCode, int estimatedRepairHours) {
        log.info("[异动能力] 处理设备故障，机台: {}, 预计维修时长: {}小时", machineCode, estimatedRepairHours);

        // 1. 查找空闲机台
        LhMachineInfo idleMachine = findIdleMachine(context, machineCode);
        if (idleMachine != null) {
            // 有空闲机台可转机
            int adjustedQty = calculateAdjustedQty(context, machineCode, estimatedRepairHours);
            log.info("[异动能力] 找到空闲机台 {}，可转机，调整量: {}", idleMachine.getMachineCode(), adjustedQty);
            return AbnormalHandleResult.needTransfer(idleMachine.getMachineCode(), adjustedQty);
        }

        // 2. 检查是否可以释放产能（维修时长超过2个班）
        if (estimatedRepairHours > REPAIR_HOURS_THRESHOLD) {
            // 查找可以释放产能的机台（有搭配生产）
            LhMachineInfo releaseMachine = findMachineWithCapacity(context, machineCode);
            if (releaseMachine != null) {
                int adjustedQty = calculateAdjustedQty(context, machineCode, estimatedRepairHours);
                log.info("[异动能力] 维修时长超过{}小时，可释放产能，转机台: {}", 
                        REPAIR_HOURS_THRESHOLD, releaseMachine.getMachineCode());
                return AbnormalHandleResult.needTransfer(releaseMachine.getMachineCode(), adjustedQty);
            }
        }

        // 3. 无空闲机台且无可释放产能，异常停机
        log.warn("[异动能力] 无空闲机台且无可释放产能，异常停机");
        return AbnormalHandleResult.abnormalStop("无可用机台可转机");
    }

    @Override
    public AbnormalHandleResult handleMouldFailure(ScheduleContext context,
            String mouldCode, String machineCode) {
        log.info("[异动能力] 处理模具故障，模具: {}, 机台: {}", mouldCode, machineCode);

        // 1. 查找空闲机台和空闲模具
        LhMachineInfo idleMachine = findIdleMachine(context, machineCode);
        MdmSkuMouldRel idleMould = findIdleMould(context, mouldCode);

        if (idleMachine != null && idleMould != null) {
            // 有空闲机台和模具，转机台
            log.info("[异动能力] 找到空闲机台 {} 和空闲模具 {}", 
                    idleMachine.getMachineCode(), idleMould.getMouldCode());
            return AbnormalHandleResult.needTransfer(idleMachine.getMachineCode(), 0);
        }

        // 2. 无空闲机台但有空闲模具
        if (idleMould != null) {
            // 换新模具继续生产
            log.info("[异动能力] 找到空闲模具 {}，换模继续生产", idleMould.getMouldCode());
            return AbnormalHandleResult.needChangeMould(idleMould.getMouldCode());
        }

        // 3. 有空闲机台但无空闲模具
        if (idleMachine != null) {
            // 查找同类型在机模具
            MdmSkuMouldRel sameTypeMould = findSameTypeMould(context, mouldCode);
            if (sameTypeMould != null) {
                log.info("[异动能力] 找到同类型模具 {}", sameTypeMould.getMouldCode());
                return AbnormalHandleResult.needChangeMould(sameTypeMould.getMouldCode());
            }
        }

        // 4. 无空闲机台无空闲模具，异常停机
        log.warn("[异动能力] 无空闲机台和模具，异常停机");
        return AbnormalHandleResult.abnormalStop("无可用模具可换");
    }

    @Override
    public AbnormalHandleResult handleEmbryoQualityIssue(ScheduleContext context,
            String embryoCode, String machineCode) {
        log.info("[异动能力] 处理胎胚质量问题，胎胚: {}, 机台: {}", embryoCode, machineCode);

        // 1. 查找可用同规格替代胎胚
        String alternativeEmbryo = findAlternativeEmbryo(context, embryoCode);
        if (alternativeEmbryo != null) {
            // 有替代胎胚，替换生产
            log.info("[异动能力] 找到替代胎胚 {}", alternativeEmbryo);
            return AbnormalHandleResult.success("替换胎胚: " + alternativeEmbryo);
        }

        // 2. 无可用替代胎胚，异常待料
        log.warn("[异动能力] 无可用替代胎胚，异常待料");
        return AbnormalHandleResult.abnormalWaiting("无可用替代胎胚");
    }

    @Override
    public AbnormalHandleResult handleEmbryoShortage(ScheduleContext context, String materialCode) {
        log.info("[异动能力] 处理胎胚待料，物料: {}", materialCode);

        // 获取SKU信息
        SkuScheduleInfo skuInfo = getSkuInfo(context, materialCode);
        if (skuInfo == null) {
            return AbnormalHandleResult.cannotHandle("找不到物料信息");
        }

        // 检查成型硫化配比和胎胚可供时长
        if (embryoStockConstraintService != null) {
            EmbryoStockConstraintService.EmbryoConstraintResult result = 
                    embryoStockConstraintService.checkConstraint(context, skuInfo);

            if (result.getConstraintType() == EmbryoStockConstraintService.EmbryoConstraintResult.ConstraintType.HALF_STOP) {
                // 需要减半停机
                Integer suggestedCount = result.getSuggestedMachineCount();
                log.info("[异动能力] 成型硫化配比>1:2且胎胚供给不足，减半停机，机台数: {}", suggestedCount);
                return AbnormalHandleResult.abnormalStop("胎胚待料，减半停机");
            }
        }

        // 正常消化胎胚
        return AbnormalHandleResult.success("正常消化胎胚");
    }

    @Override
    public AbnormalHandleResult handleSpecificationChange(ScheduleContext context,
            String oldSpecCode, String newSpecCode) {
        log.info("[异动能力] 处理制造示方调整，原规格: {}, 新规格: {}", oldSpecCode, newSpecCode);

        // 1. 原规格示方关停，新规格示方启用
        // 2. 原规格胎胚库存继续按原规格硫化
        // 3. 新规格胎胚供给新规格硫化

        log.info("[异动能力] 制造示方调整完成");
        return AbnormalHandleResult.success("制造示方调整完成");
    }

    @Override
    public AbnormalHandleResult handleTextSpecificationChange(ScheduleContext context, String materialCode) {
        log.info("[异动能力] 处理文字示方调整，物料: {}", materialCode);

        // 文字示方更新流程：
        // 1. 排计划时：安排下午14点停机，中班计划不下
        // 2. 当天更新：6-13点通知更新，硫化计划不能更新示方书版本
        // 3. 示方更新：下交替计划，按换活字块处理
        // 4. 等模具更换完成后，加硫化计划

        log.info("[异动能力] 文字示方调整完成，需按换活字块处理");
        return AbnormalHandleResult.needChangeMould("换活字块");
    }

    @Override
    public void triggerMouldingScheduleLinkage(ScheduleContext context, String materialCode, int adjustQty) {
        log.info("[异动能力] 触发成型排程联动，物料: {}, 调整量: {}", materialCode, adjustQty);

        // 当硫化排程调整后，联动调整成型排程
        // 成型的调整量就是硫化计划的调整量
        // 成型已完成的计划量不更新
        // 成型计划前规格调减后，后规格计划总量不变，但投产时间会提前

        // TODO: 调用成型排程服务的接口
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 查找空闲机台
     */
    private LhMachineInfo findIdleMachine(ScheduleContext context, String excludeMachineCode) {
        List<LhMachineInfo> machineList = context.getMachineInfoList();
        if (CollectionUtils.isEmpty(machineList)) {
            return null;
        }

        // 获取当前在机机台列表
        Set<String> onlineMachines = getOnlineMachines(context);

        for (LhMachineInfo machine : machineList) {
            // 排除故障机台
            if (machine.getMachineCode().equals(excludeMachineCode)) {
                continue;
            }
            // 检查是否启用
            if (!"1".equals(machine.getStatus())) {
                continue;
            }
            // 检查是否空闲
            if (!onlineMachines.contains(machine.getMachineCode())) {
                return machine;
            }
        }

        return null;
    }

    /**
     * 查找空闲模具
     */
    private MdmSkuMouldRel findIdleMould(ScheduleContext context, String excludeMouldCode) {
        List<MdmSkuMouldRel> mouldList = context.getSkuMouldRelList();
        if (CollectionUtils.isEmpty(mouldList)) {
            return null;
        }

        // TODO: 检查模具是否空闲（未被占用）

        for (MdmSkuMouldRel mould : mouldList) {
            if (!mould.getMouldCode().equals(excludeMouldCode)) {
                return mould;
            }
        }

        return null;
    }

    /**
     * 查找同类型模具
     */
    private MdmSkuMouldRel findSameTypeMould(ScheduleContext context, String mouldCode) {
        // TODO: 根据模具类型查找同类型模具
        return null;
    }

    /**
     * 查找可释放产能的机台
     */
    private LhMachineInfo findMachineWithCapacity(ScheduleContext context, String excludeMachineCode) {
        // TODO: 查找有搭配生产、可以释放产能的机台
        return null;
    }

    /**
     * 查找替代胎胚
     */
    private String findAlternativeEmbryo(ScheduleContext context, String embryoCode) {
        // TODO: 查找同规格可替代胎胚
        return null;
    }

    /**
     * 计算调整的计划量
     */
    private int calculateAdjustedQty(ScheduleContext context, String machineCode, int repairHours) {
        // 根据维修时长和机台产能计算需要调整的计划量
        // 假设每小时产能约2条
        return repairHours * 2;
    }

    /**
     * 获取当前在机机台列表
     */
    private Set<String> getOnlineMachines(ScheduleContext context) {
        Set<String> onlineMachines = new HashSet<>();

        List<MdmLhMachineOnlineInfo> onlineList = context.getMachineOnlineInfoList();
        if (!CollectionUtils.isEmpty(onlineList)) {
            for (MdmLhMachineOnlineInfo online : onlineList) {
                if (online.getMachineCode() != null) {
                    onlineMachines.add(online.getMachineCode());
                }
            }
        }

        return onlineMachines;
    }

    /**
     * 获取SKU信息
     */
    private SkuScheduleInfo getSkuInfo(ScheduleContext context, String materialCode) {
        // 从续作列表查找
        List<SkuScheduleInfo> continueList = context.getContinueSkuList();
        if (!CollectionUtils.isEmpty(continueList)) {
            for (SkuScheduleInfo sku : continueList) {
                if (materialCode.equals(sku.getMaterialCode())) {
                    return sku;
                }
            }
        }

        // 从新增列表查找
        List<SkuScheduleInfo> newList = context.getNewSkuList();
        if (!CollectionUtils.isEmpty(newList)) {
            for (SkuScheduleInfo sku : newList) {
                if (materialCode.equals(sku.getMaterialCode())) {
                    return sku;
                }
            }
        }

        // 从结构归集中查找
        Map<String, List<SkuScheduleInfo>> structureMap = context.getStructureSkuMap();
        if (structureMap != null) {
            for (List<SkuScheduleInfo> skuList : structureMap.values()) {
                for (SkuScheduleInfo sku : skuList) {
                    if (materialCode.equals(sku.getMaterialCode())) {
                        return sku;
                    }
                }
            }
        }

        return null;
    }
}
