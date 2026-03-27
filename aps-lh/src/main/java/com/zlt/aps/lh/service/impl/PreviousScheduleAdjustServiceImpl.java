package com.zlt.aps.lh.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zlt.aps.lh.api.domain.entity.*;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;
import com.zlt.aps.lh.api.enums.SkuStatusEnum;
import com.zlt.aps.lh.mapper.LhScheduleResultMapper;
import com.zlt.aps.lh.mapper.LhShiftFinishQtyMapper;
import com.zlt.aps.lh.service.PreviousScheduleAdjustService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * 前日排程调整服务实现
 * 
 * <p>S4.1 根据夜班完成情况调整当天早班/中班计划量</p>
 *
 * @author zlt
 * @date 2026-03-24
 */
@Slf4j
@Service
public class PreviousScheduleAdjustServiceImpl implements PreviousScheduleAdjustService {

    @Autowired
    private LhScheduleResultMapper scheduleResultMapper;

    @Autowired
    private LhShiftFinishQtyMapper shiftFinishQtyMapper;

    /** 收尾标注阈值：3天内的产能 */
    private static final int ENDING_THRESHOLD_DAYS = 3;

    @Override
    public void copyAndAdjust(ScheduleContext context) {
        log.info("[S4.1] 开始复制并调整前日排程...");

        String factoryCode = context.getFactoryCode();
        Date scheduleDate = context.getScheduleDate();

        // 1. 获取T-1日的排程结果（夜班）
        List<LhScheduleResult> previousResults = getPreviousScheduleResults(factoryCode, scheduleDate);
        if (CollectionUtils.isEmpty(previousResults)) {
            log.info("[S4.1] 没有前日排程数据，跳过调整");
            return;
        }

        // 2. 获取班次完成量
        Map<String, Map<Integer, Integer>> finishQtyMap = getShiftFinishQtyMap(factoryCode, scheduleDate);

        // 3. 初始化需要继续排产的SKU列表
        List<SkuScheduleInfo> continueSkuList = new ArrayList<>();
        Set<String> completedSkuSet = new HashSet<>();

        // 4. 遍历前日排程结果，判断是否收尾
        for (LhScheduleResult result : previousResults) {
            String materialCode = result.getMaterialCode();
            String machineCode = result.getLhMachineCode();

            // 获取各班次完成量
            Map<Integer, Integer> shiftFinish = finishQtyMap.getOrDefault(
                    machineCode + "_" + materialCode, new HashMap<>());

            // 计算总计划量和总完成量
            int totalPlanQty = calculateTotalPlanQty(result);
            int totalFinishQty = calculateTotalFinishQty(result, shiftFinish);

            // 判断是否已收尾
            if (isSkuCompleted(result, totalFinishQty)) {
                completedSkuSet.add(materialCode);
                log.info("[S4.1] SKU {} 已收尾，计划量: {}, 完成量: {}", 
                        materialCode, totalPlanQty, totalFinishQty);
                continue;
            }

            // 未收尾，需要继续排产
            SkuScheduleInfo skuInfo = new SkuScheduleInfo();
            skuInfo.setMaterialCode(materialCode);
            skuInfo.setMaterialDesc(result.getMaterialDesc());
            skuInfo.setSpecCode(result.getSpecCode());
            skuInfo.setStructureName(result.getStructureName());
            skuInfo.setEmbryoCode(result.getEmbryoCode());
            skuInfo.setCurrentMachineCode(machineCode);
            skuInfo.setScheduled(true);

            // 计算剩余待排量
            int remainingQty = totalPlanQty - totalFinishQty;
            skuInfo.setPendingScheduleQty(remainingQty);

            // 判断是否为收尾SKU（3天内可收尾）
            int eightShiftCapacity = getEightShiftCapacity(context);
            if (remainingQty <= eightShiftCapacity * ENDING_THRESHOLD_DAYS) {
                skuInfo.setSkuStatus(SkuStatusEnum.ENDING);
            } else {
                skuInfo.setSkuStatus(SkuStatusEnum.NORMAL);
            }

            continueSkuList.add(skuInfo);
            log.info("[S4.1] SKU {} 需要继续排产，剩余量: {}", materialCode, remainingQty);
        }

        // 5. 更新上下文
        context.setContinueSkuList(continueSkuList);

        // 6. 标记3天内收尾的SKU
        markEndingSkus(context, continueSkuList);

        log.info("[S4.1] 前日排程调整完成，续作SKU: {}个，已收尾SKU: {}个", 
                continueSkuList.size(), completedSkuSet.size());
    }

    @Override
    public List<LhScheduleResult> getPreviousScheduleResults(String factoryCode, Date scheduleDate) {
        if (factoryCode == null || scheduleDate == null) {
            return Collections.emptyList();
        }

        // 计算T-1日
        Calendar cal = Calendar.getInstance();
        cal.setTime(scheduleDate);
        cal.add(Calendar.DAY_OF_MONTH, -1);
        Date previousDate = cal.getTime();

        // 查询前日排程结果 - 使用MyBatis-Plus QueryWrapper
        LambdaQueryWrapper<LhScheduleResult> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(LhScheduleResult::getFactoryCode, factoryCode)
                .eq(LhScheduleResult::getScheduleDate, previousDate)
                .eq(LhScheduleResult::getIsDelete, 0);

        return scheduleResultMapper.selectList(queryWrapper);
    }

    @Override
    public int adjustPlanQtyByActual(LhScheduleResult previousResult, int actualFinishQty) {
        if (previousResult == null) {
            return 0;
        }

        int totalPlanQty = calculateTotalPlanQty(previousResult);
        int remainingQty = totalPlanQty - actualFinishQty;

        // 剩余量不能为负
        return Math.max(remainingQty, 0);
    }

    @Override
    public boolean isSkuCompleted(LhScheduleResult previousResult, int actualFinishQty) {
        if (previousResult == null) {
            return false;
        }

        // 判断依据：月计划量 - 已完成合格量 <= 0
        Integer totalPlanQty = previousResult.getDailyPlanQty();
        if (totalPlanQty == null || totalPlanQty <= 0) {
            return true;
        }

        return actualFinishQty >= totalPlanQty;
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 获取班次完成量Map
     */
    private Map<String, Map<Integer, Integer>> getShiftFinishQtyMap(String factoryCode, Date scheduleDate) {
        Map<String, Map<Integer, Integer>> resultMap = new HashMap<>();

        // 查询T-1日的完成量
        Calendar cal = Calendar.getInstance();
        cal.setTime(scheduleDate);
        cal.add(Calendar.DAY_OF_MONTH, -1);
        Date previousDate = cal.getTime();

        // 使用MyBatis-Plus QueryWrapper查询
        LambdaQueryWrapper<LhShiftFinishQty> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(LhShiftFinishQty::getScheduleDate, previousDate)
                .eq(LhShiftFinishQty::getIsDelete, 0);

        List<LhShiftFinishQty> finishList = shiftFinishQtyMapper.selectList(queryWrapper);
        if (!CollectionUtils.isEmpty(finishList)) {
            for (LhShiftFinishQty finish : finishList) {
                String key = finish.getLhMachineCode() + "_" + finish.getMaterialCode();
                Map<Integer, Integer> shiftMap = resultMap.computeIfAbsent(key, k -> new HashMap<>());
                // 将各班次完成量放入Map
                if (finish.getClass1FinishQty() != null) {
                    shiftMap.put(1, finish.getClass1FinishQty());
                }
                if (finish.getClass2FinishQty() != null) {
                    shiftMap.put(2, finish.getClass2FinishQty());
                }
                if (finish.getClass3FinishQty() != null) {
                    shiftMap.put(3, finish.getClass3FinishQty());
                }
                if (finish.getClass4FinishQty() != null) {
                    shiftMap.put(4, finish.getClass4FinishQty());
                }
                if (finish.getClass5FinishQty() != null) {
                    shiftMap.put(5, finish.getClass5FinishQty());
                }
                if (finish.getClass6FinishQty() != null) {
                    shiftMap.put(6, finish.getClass6FinishQty());
                }
                if (finish.getClass7FinishQty() != null) {
                    shiftMap.put(7, finish.getClass7FinishQty());
                }
                if (finish.getClass8FinishQty() != null) {
                    shiftMap.put(8, finish.getClass8FinishQty());
                }
            }
        }

        return resultMap;
    }

    /**
     * 计算总计划量
     */
    private int calculateTotalPlanQty(LhScheduleResult result) {
        int total = 0;
        if (result.getClass1PlanQty() != null) {
            total += result.getClass1PlanQty();
        }
        if (result.getClass2PlanQty() != null) {
            total += result.getClass2PlanQty();
        }
        if (result.getClass3PlanQty() != null) {
            total += result.getClass3PlanQty();
        }
        if (result.getClass4PlanQty() != null) {
            total += result.getClass4PlanQty();
        }
        if (result.getClass5PlanQty() != null) {
            total += result.getClass5PlanQty();
        }
        if (result.getClass6PlanQty() != null) {
            total += result.getClass6PlanQty();
        }
        if (result.getClass7PlanQty() != null) {
            total += result.getClass7PlanQty();
        }
        if (result.getClass8PlanQty() != null) {
            total += result.getClass8PlanQty();
        }
        return total;
    }

    /**
     * 计算总完成量
     */
    private int calculateTotalFinishQty(LhScheduleResult result, Map<Integer, Integer> shiftFinish) {
        int total = 0;
        // 优先使用MES回报的完成量
        if (result.getClass1FinishQty() != null) {
            total += result.getClass1FinishQty();
        } else if (shiftFinish.containsKey(1)) {
            total += shiftFinish.get(1);
        }
        if (result.getClass2FinishQty() != null) {
            total += result.getClass2FinishQty();
        } else if (shiftFinish.containsKey(2)) {
            total += shiftFinish.get(2);
        }
        if (result.getClass3FinishQty() != null) {
            total += result.getClass3FinishQty();
        } else if (shiftFinish.containsKey(3)) {
            total += shiftFinish.get(3);
        }
        if (result.getClass4FinishQty() != null) {
            total += result.getClass4FinishQty();
        } else if (shiftFinish.containsKey(4)) {
            total += shiftFinish.get(4);
        }
        if (result.getClass5FinishQty() != null) {
            total += result.getClass5FinishQty();
        } else if (shiftFinish.containsKey(5)) {
            total += shiftFinish.get(5);
        }
        if (result.getClass6FinishQty() != null) {
            total += result.getClass6FinishQty();
        } else if (shiftFinish.containsKey(6)) {
            total += shiftFinish.get(6);
        }
        if (result.getClass7FinishQty() != null) {
            total += result.getClass7FinishQty();
        } else if (shiftFinish.containsKey(7)) {
            total += shiftFinish.get(7);
        }
        if (result.getClass8FinishQty() != null) {
            total += result.getClass8FinishQty();
        } else if (shiftFinish.containsKey(8)) {
            total += shiftFinish.get(8);
        }
        return total;
    }

    /**
     * 获取8班产能
     */
    private int getEightShiftCapacity(ScheduleContext context) {
        // 默认每班16条，8班128条
        return 128;
    }

    /**
     * 标记3天内收尾的SKU
     */
    private void markEndingSkus(ScheduleContext context, List<SkuScheduleInfo> skuList) {
        if (CollectionUtils.isEmpty(skuList)) {
            return;
        }

        int eightShiftCapacity = getEightShiftCapacity(context);
        int threeDaysCapacity = eightShiftCapacity * ENDING_THRESHOLD_DAYS;

        for (SkuScheduleInfo skuInfo : skuList) {
            Integer pendingQty = skuInfo.getPendingScheduleQty();
            if (pendingQty != null && pendingQty <= threeDaysCapacity) {
                skuInfo.setSkuStatus(SkuStatusEnum.ENDING);
                log.info("[S4.1] SKU {} 标记为收尾状态，剩余量: {}", 
                        skuInfo.getMaterialCode(), pendingQty);
            }
        }
    }
}
