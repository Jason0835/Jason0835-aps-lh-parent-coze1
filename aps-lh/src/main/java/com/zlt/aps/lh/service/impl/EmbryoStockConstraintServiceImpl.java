package com.zlt.aps.lh.service.impl;

import com.zlt.aps.lh.api.domain.entity.LhParams;
import com.zlt.aps.lh.api.domain.entity.LhScheduleResult;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;
import com.zlt.aps.lh.service.EmbryoStockConstraintService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 胎胚库存约束服务实现
 * 
 * <p>胎胚库存约束规则：</p>
 * <ul>
 *   <li>若成型硫化配比 <= 1:2，硫化正常消化胎胚，硫化排程不调整</li>
 *   <li>若成型硫化配比 > 1:2 且成型可供硫化时长 <= 1个班时，硫化机减半（取整）停机</li>
 * </ul>
 *
 * @author zlt
 * @date 2026-03-24
 */
@Slf4j
@Service
public class EmbryoStockConstraintServiceImpl implements EmbryoStockConstraintService {

    /** 成型硫化配比阈值 - 超过此值需要检查胎胚供给 */
    private static final double RATIO_THRESHOLD = 2.0;

    /** 每班小时数 */
    private static final int SHIFT_HOURS = 8;

    /** 默认硫化时间(秒) - 1小时 */
    private static final int DEFAULT_SULPHUR_TIME = 3600;

    @Override
    public EmbryoConstraintResult checkConstraint(ScheduleContext context, SkuScheduleInfo skuInfo) {
        // 1. 获取胎胚库存
        Integer embryoStock = skuInfo.getEmbryoStock();
        if (embryoStock == null || embryoStock <= 0) {
            // 胎胚库存为0，需要检查是否有胎胚供应
            log.warn("SKU {} 胎胚库存为空", skuInfo.getMaterialCode());
            return EmbryoConstraintResult.insufficient();
        }

        // 2. 计算成型硫化配比
        double ratio = calculateMouldingSulphurRatio(context, skuInfo);

        // 3. 根据配比判断约束类型
        if (ratio <= RATIO_THRESHOLD) {
            // 成型硫化配比 <= 1:2，正常消化
            log.debug("SKU {} 成型硫化配比 {} <= 2，正常消化胎胚", skuInfo.getMaterialCode(), ratio);
            return EmbryoConstraintResult.normalDigest();
        }

        // 4. 配比 > 1:2，检查胎胚可供硫化时长
        int sulphurMachineCount = getSulphurMachineCount(context, skuInfo);
        int mouldQty = skuInfo.getUseMouldQty() != null ? skuInfo.getUseMouldQty() : 2;
        int sulphurTime = skuInfo.getSulphurTime() != null ? skuInfo.getSulphurTime() : DEFAULT_SULPHUR_TIME;

        double availableHours = calculateEmbryoAvailableHours(
                embryoStock, sulphurMachineCount, mouldQty, sulphurTime);

        // 5. 判断是否需要减半停机
        if (availableHours <= SHIFT_HOURS) {
            // 可供硫化时长 <= 1个班，硫化机减半停机
            int suggestedCount = Math.max(1, sulphurMachineCount / 2);
            log.warn("SKU {} 成型硫化配比 {} > 2 且可供硫化时长 {} 小时 <= 1班，建议减半停机，机台数: {} -> {}", 
                    skuInfo.getMaterialCode(), ratio, availableHours, sulphurMachineCount, suggestedCount);
            return EmbryoConstraintResult.halfStop(suggestedCount);
        }

        // 6. 可供时长足够，通过约束
        log.debug("SKU {} 成型硫化配比 {} > 2 但可供硫化时长 {} 小时 > 1班，正常排产", 
                skuInfo.getMaterialCode(), ratio, availableHours);
        return EmbryoConstraintResult.pass();
    }

    @Override
    public Map<Integer, Integer> adjustShiftPlanByEmbryoConstraint(ScheduleContext context,
            SkuScheduleInfo skuInfo, Map<Integer, Integer> shiftPlanMap) {
        if (shiftPlanMap == null || shiftPlanMap.isEmpty()) {
            return shiftPlanMap;
        }

        EmbryoConstraintResult result = checkConstraint(context, skuInfo);

        // 无需调整的情况
        if (result.isPassed() || result.getConstraintType() == EmbryoConstraintResult.ConstraintType.NORMAL_DIGEST) {
            return shiftPlanMap;
        }

        // 需要减半的情况
        if (result.getConstraintType() == EmbryoConstraintResult.ConstraintType.HALF_STOP) {
            Map<Integer, Integer> adjustedPlan = new HashMap<>();
            double ratio = 0.5; // 减半

            for (Map.Entry<Integer, Integer> entry : shiftPlanMap.entrySet()) {
                int adjustedQty = (int) Math.floor(entry.getValue() * ratio);
                adjustedPlan.put(entry.getKey(), Math.max(adjustedQty, 0));
            }

            log.info("SKU {} 因胎胚库存约束调整班次计划量: {} -> {}", 
                    skuInfo.getMaterialCode(), shiftPlanMap, adjustedPlan);
            return adjustedPlan;
        }

        // 胎胚不足，返回空计划
        if (result.getConstraintType() == EmbryoConstraintResult.ConstraintType.INSUFFICIENT) {
            log.warn("SKU {} 胎胚库存不足，清空班次计划", skuInfo.getMaterialCode());
            return new HashMap<>();
        }

        return shiftPlanMap;
    }

    @Override
    public double calculateEmbryoAvailableHours(Integer embryoStock, int sulphurMachineCount,
            int mouldQty, int sulphurTimeSeconds) {
        if (embryoStock == null || embryoStock <= 0 || sulphurMachineCount <= 0 
                || mouldQty <= 0 || sulphurTimeSeconds <= 0) {
            return 0;
        }

        // 胎胚库存可供硫化时长 = 胎胚库存 / 硫化机台数 / 模数 / 硫化时间
        // 单位转换：硫化时间是秒，结果转换为小时
        double availableSeconds = (double) embryoStock / sulphurMachineCount / mouldQty * sulphurTimeSeconds;
        return availableSeconds / 3600.0;
    }

    @Override
    public double calculateMouldingSulphurRatio(ScheduleContext context, SkuScheduleInfo skuInfo) {
        // 成型硫化配比 = 硫化机台数 / 成型机台数
        // 如果没有成型机台数信息，则根据胎胚供给和硫化需求计算

        int sulphurMachineCount = getSulphurMachineCount(context, skuInfo);
        int mouldingMachineCount = getMouldingMachineCount(context, skuInfo);

        if (mouldingMachineCount <= 0) {
            // 如果没有成型机台信息，默认配比为1:1（即1.0）
            return 1.0;
        }

        return (double) sulphurMachineCount / mouldingMachineCount;
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 获取该SKU对应的硫化机台数
     */
    private int getSulphurMachineCount(ScheduleContext context, SkuScheduleInfo skuInfo) {
        // 从当前排程上下文中获取该SKU已分配的机台数
        // 如果没有，则默认为1
        if (skuInfo.getCurrentMachineCode() != null) {
            return 1;
        }

        // 从排程结果中统计
        int count = 0;
        if (context.getScheduleResultList() != null) {
            for (LhScheduleResult result : context.getScheduleResultList()) {
                if (skuInfo.getMaterialCode().equals(result.getMaterialCode())) {
                    count++;
                }
            }
        }

        return Math.max(count, 1);
    }

    /**
     * 获取该SKU胎胚对应的成型机台数
     */
    private int getMouldingMachineCount(ScheduleContext context, SkuScheduleInfo skuInfo) {
        // TODO: 从成型排程中获取对应胎胚的机台数
        // 这里需要与成型排程系统集成

        // 默认值：假设成型硫化配比为1:1
        // 实际应该从上下文或接口获取
        String ratioStr = getParamValue(context, "DEFAULT_MOULDING_SULPHUR_RATIO", "1.0");
        try {
            double defaultRatio = Double.parseDouble(ratioStr);
            if (defaultRatio > 0) {
                int sulphurCount = getSulphurMachineCount(context, skuInfo);
                return (int) Math.ceil(sulphurCount / defaultRatio);
            }
        } catch (NumberFormatException e) {
            log.warn("参数 DEFAULT_MOULDING_SULPHUR_RATIO 配置错误: {}", ratioStr);
        }

        return 1;
    }

    /**
     * 获取参数值
     */
    private String getParamValue(ScheduleContext context, String paramCode, String defaultValue) {
        List<LhParams> paramsList = context.getLhParams() != null 
                ? java.util.Collections.singletonList(context.getLhParams()) 
                : null;

        // 从参数列表中查找
        if (!CollectionUtils.isEmpty(paramsList)) {
            for (LhParams param : paramsList) {
                if (paramCode.equals(param.getParamCode())) {
                    return param.getParamValue();
                }
            }
        }

        // 尝试从上下文的参数缓存中获取
        String value = context.getParamValue(paramCode);
        return value != null ? value : defaultValue;
    }
}
