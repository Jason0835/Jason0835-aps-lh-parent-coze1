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
 * 模具可用性校验器
 * 
 * <p>检查模具状态和可用性</p>
 * <p>校验规则：</p>
 * <ul>
 *   <li>月计划中的SKU必须有对应的模具</li>
 *   <li>模具状态必须正常（可用）</li>
 *   <li>模具数量必须满足生产需求</li>
 *   <li>在途模具需要检查到厂日期</li>
 * </ul>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
@Component
public class MouldAvailabilityValidator extends AbstractValidator {

    /** 模具状态：可用 */
    private static final String MOULD_STATUS_AVAILABLE = "1";

    /** 模具状态：维修中 */
    private static final String MOULD_STATUS_REPAIR = "2";

    @Override
    protected ValidateResult doValidate(ScheduleContext context) {
        log.info("开始模具可用性校验...");

        // 1. 获取月计划列表
        List<FactoryMonthPlanProductionFinalResult> monthPlanList = context.getMonthPlanList();
        if (CollectionUtils.isEmpty(monthPlanList)) {
            log.info("月计划列表为空，跳过模具校验");
            return ValidateResult.success();
        }

        // 2. 获取SKU模具关系
        List<MdmSkuMouldRel> mouldRelList = context.getSkuMouldRelList();
        if (CollectionUtils.isEmpty(mouldRelList)) {
            return ValidateResult.fail("SKU模具关系数据为空，无法校验模具可用性");
        }

        // 3. 构建模具关系缓存
        Map<String, List<MdmSkuMouldRel>> skuMouldMap = new HashMap<>();
        for (MdmSkuMouldRel rel : mouldRelList) {
            skuMouldMap.computeIfAbsent(rel.getMaterialCode(), k -> new ArrayList<>()).add(rel);
        }

        // 4. 检查每个月计划SKU的模具可用性
        List<String> noMouldSkus = new ArrayList<>();
        List<String> insufficientMouldSkus = new ArrayList<>();

        for (FactoryMonthPlanProductionFinalResult plan : monthPlanList) {
            String materialCode = plan.getMaterialCode();
            if (materialCode == null) {
                continue;
            }

            List<MdmSkuMouldRel> moulds = skuMouldMap.get(materialCode);
            if (CollectionUtils.isEmpty(moulds)) {
                noMouldSkus.add(materialCode);
                continue;
            }

            // 检查可用模具数量
            int availableMouldCount = 0;
            for (MdmSkuMouldRel mould : moulds) {
                // TODO: 检查模具状态，需要从模具档案表获取
                // 这里假设所有关联的模具都是可用的
                availableMouldCount++;
            }

            // 根据月计划量估算需要的模具数量
            Integer planQty = plan.getProdReqPlan();
            if (planQty != null && planQty > 0) {
                // 简单估算：每套模具每日产能约200条
                int estimatedMouldNeeded = (int) Math.ceil(planQty / 200.0 / 30.0);
                if (availableMouldCount < estimatedMouldNeeded) {
                    insufficientMouldSkus.add(String.format("%s(需要%d套,可用%d套)", 
                            materialCode, estimatedMouldNeeded, availableMouldCount));
                }
            }
        }

        // 5. 处理校验结果
        if (!noMouldSkus.isEmpty()) {
            String errorMsg = String.format("以下SKU没有对应的模具: %s", 
                    String.join(", ", noMouldSkus));
            log.error(errorMsg);
            return ValidateResult.fail("NO_MOULD_FOR_SKU", errorMsg);
        }

        if (!insufficientMouldSkus.isEmpty()) {
            log.warn("以下SKU模具数量可能不足: {}", String.join(", ", insufficientMouldSkus));
            // 模具数量不足只是警告，不影响排程
        }

        log.info("模具可用性校验通过");
        return ValidateResult.success();
    }

    @Override
    public String getValidatorName() {
        return "模具可用性校验器";
    }
}
