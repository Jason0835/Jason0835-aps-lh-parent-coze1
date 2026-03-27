package com.zlt.aps.lh.strategy;

import com.zlt.aps.lh.api.dto.FirstCheckCounter;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;
import com.zlt.aps.lh.api.enums.MouldChangeTypeEnum;
import com.zlt.aps.lh.api.strategy.IFirstCheckBalanceStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 首检均衡策略实现
 * 
 * <p>实现首检任务的均衡分配</p>
 * <p>首检规则：</p>
 * <ul>
 *   <li>换模、喷砂清洗、保养、维修后需要首检</li>
 *   <li>干冰清洗不需要首检（在机清洗）</li>
 *   <li>早班和中班的首件需要均衡，每个班不能超过5台</li>
 *   <li>首检时间约1小时</li>
 * </ul>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
@Component
public class FirstCheckBalanceStrategyImpl implements IFirstCheckBalanceStrategy {

    /** 换模时长(小时) */
    private static final double MOULD_CHANGE_HOURS = 4.0;

    /** 首检时长(小时) */
    private static final double FIRST_CHECK_HOURS = 1.0;

    /** 早班首检上限 */
    private static final int MORNING_FIRST_CHECK_LIMIT = 5;

    /** 中班首检上限 */
    private static final int AFTERNOON_FIRST_CHECK_LIMIT = 5;

    /** 班次代码：早班 */
    private static final int SHIFT_MORNING = 2;

    /** 班次代码：中班 */
    private static final int SHIFT_AFTERNOON = 3;

    /** 中班禁止换模时间点 */
    private static final int AFTERNOON_CUTOFF_HOUR = 20;

    @Override
    public String getStrategyCode() {
        return "FIRST_CHECK_BALANCE";
    }

    @Override
    public String getStrategyName() {
        return "首检均衡策略";
    }

    @Override
    public List<SkuScheduleInfo> collectFirstCheckTasks(ScheduleContext context) {
        List<SkuScheduleInfo> firstCheckTasks = new ArrayList<>();

        // 收集需要首检的任务
        // 包括：换模、喷砂清洗、保养、维修（排除干冰清洗）
        List<SkuScheduleInfo> newSkuList = context.getNewSkuList();
        if (newSkuList != null) {
            for (SkuScheduleInfo skuInfo : newSkuList) {
                if (needFirstCheck(context, skuInfo)) {
                    firstCheckTasks.add(skuInfo);
                }
            }
        }

        log.info("[首检均衡] 收集到需要首检的任务数量: {}", firstCheckTasks.size());
        return firstCheckTasks;
    }

    @Override
    public void assignToShifts(ScheduleContext context, List<SkuScheduleInfo> firstCheckTasks,
            FirstCheckCounter counter) {
        if (firstCheckTasks == null || firstCheckTasks.isEmpty()) {
            return;
        }

        // 按收尾时间排序
        firstCheckTasks.sort((a, b) -> {
            Date endTimeA = a.getProductionEndTime();
            Date endTimeB = b.getProductionEndTime();
            if (endTimeA == null && endTimeB == null) {
                return 0;
            }
            if (endTimeA == null) {
                return 1;
            }
            if (endTimeB == null) {
                return -1;
            }
            return endTimeA.compareTo(endTimeB);
        });

        // 均衡分配到早班和中班
        for (SkuScheduleInfo skuInfo : firstCheckTasks) {
            int assignedShift = assignToOptimalShift(context, skuInfo, counter);

            // 更新计数器
            counter.incrementByShift(assignedShift);

            // 计算首检完成时间
            Date firstCheckEndTime = calculateFirstCheckEndTime(context, skuInfo, assignedShift);
            skuInfo.setProductionStartTime(firstCheckEndTime);

            log.debug("[首检均衡] SKU {} 分配到班次 {}，首检完成时间: {}", 
                    skuInfo.getMaterialCode(), assignedShift, firstCheckEndTime);
        }

        log.info("[首检均衡] 首检任务分配完成，早班: {}台，中班: {}台", 
                counter.getMorningCount(), counter.getAfternoonCount());
    }

    @Override
    public Date calculateFirstCheckEndTime(ScheduleContext context, SkuScheduleInfo skuInfo, int shiftCode) {
        // 获取机台收尾时间作为换模开始时间
        Date startTime = skuInfo.getProductionEndTime();
        if (startTime == null) {
            // 如果没有收尾时间，使用排程日期的班次开始时间
            startTime = getShiftStartTime(context, shiftCode);
        }

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(startTime);

        // 检查收尾时间是否落在20点之后
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        if (hour >= AFTERNOON_CUTOFF_HOUR || hour < 6) {
            // 20点之后或6点之前，调整到次日早班6点开始
            calendar.set(Calendar.HOUR_OF_DAY, 6);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            if (hour >= AFTERNOON_CUTOFF_HOUR) {
                calendar.add(Calendar.DAY_OF_MONTH, 1);
            }
        }

        // 加上换模时间（含预热）
        calendar.add(Calendar.HOUR, (int) MOULD_CHANGE_HOURS);

        // 加上首检时长
        calendar.add(Calendar.HOUR, (int) FIRST_CHECK_HOURS);

        return calendar.getTime();
    }

    @Override
    public boolean isAfternoonWindowAvailable(ScheduleContext context, double requiredHours) {
        // 中班时间窗口: 14:00 - 20:00 = 6小时
        // 换模需要4小时，首检需要1小时，总共5小时
        // 所以中班只能安排一次换模+首检
        double windowHours = 6.0;
        return windowHours >= requiredHours;
    }

    /**
     * 分配到最优班次
     * 
     * <p>均衡规则：</p>
     * <ul>
     *   <li>每个班次首检不超过5台</li>
     *   <li>优先分配到操作数少的班次</li>
     *   <li>考虑20点后不换模的约束</li>
     * </ul>
     */
    private int assignToOptimalShift(ScheduleContext context, SkuScheduleInfo skuInfo, 
            FirstCheckCounter counter) {
        // 获取当前各班次的首检数量
        int morningCount = counter.getMorningCount();
        int afternoonCount = counter.getAfternoonCount();

        // 检查收尾时间是否影响班次选择
        Date endTime = skuInfo.getProductionEndTime();
        boolean canUseMorning = morningCount < MORNING_FIRST_CHECK_LIMIT;
        boolean canUseAfternoon = afternoonCount < AFTERNOON_FIRST_CHECK_LIMIT;

        // 检查中班时间窗口
        if (canUseAfternoon && endTime != null) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(endTime);
            cal.add(Calendar.HOUR, (int) (MOULD_CHANGE_HOURS + FIRST_CHECK_HOURS));

            // 如果换模完成时间超过20点，不能安排在中班
            int completeHour = cal.get(Calendar.HOUR_OF_DAY);
            if (completeHour >= AFTERNOON_CUTOFF_HOUR) {
                canUseAfternoon = false;
            }
        }

        // 都不可用，强制分配到早班（次日）
        if (!canUseMorning && !canUseAfternoon) {
            log.warn("[首检均衡] 早班和中班首检数量都已达到上限，强制分配到次日早班");
            return SHIFT_MORNING;
        }

        // 都可用，选择数量较少的班次
        if (canUseMorning && canUseAfternoon) {
            return morningCount <= afternoonCount ? SHIFT_MORNING : SHIFT_AFTERNOON;
        }

        // 只有一个可用
        return canUseMorning ? SHIFT_MORNING : SHIFT_AFTERNOON;
    }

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
     */
    private boolean needFirstCheck(ScheduleContext context, SkuScheduleInfo skuInfo) {
        // 续作不需要首检
        if (skuInfo.getCurrentMachineCode() != null) {
            return false;
        }

        // 新增SKU需要首检（因为是换模上机）
        // TODO: 更精确的判断逻辑，需要区分换模、换活字块、干冰清洗等情况

        return true;
    }

    /**
     * 获取班次开始时间
     */
    private Date getShiftStartTime(ScheduleContext context, int shiftCode) {
        Date scheduleDate = context.getScheduleDate();
        if (scheduleDate == null) {
            scheduleDate = new Date();
        }

        Calendar cal = Calendar.getInstance();
        cal.setTime(scheduleDate);

        switch (shiftCode) {
            case SHIFT_MORNING:
                cal.set(Calendar.HOUR_OF_DAY, 6);
                break;
            case SHIFT_AFTERNOON:
                cal.set(Calendar.HOUR_OF_DAY, 14);
                break;
            default:
                cal.set(Calendar.HOUR_OF_DAY, 6);
        }

        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);

        return cal.getTime();
    }

    /**
     * 检查首检均衡是否满足
     *
     * @param counter 首检计数器
     * @return true-满足均衡, false-不满足
     */
    public boolean isBalanceValid(FirstCheckCounter counter) {
        int morningCount = counter.getMorningCount();
        int afternoonCount = counter.getAfternoonCount();

        // 检查是否超过上限
        if (morningCount > MORNING_FIRST_CHECK_LIMIT) {
            log.warn("[首检均衡] 早班首检数量 {} 超过上限 {}", morningCount, MORNING_FIRST_CHECK_LIMIT);
            return false;
        }

        if (afternoonCount > AFTERNOON_FIRST_CHECK_LIMIT) {
            log.warn("[首检均衡] 中班首检数量 {} 超过上限 {}", afternoonCount, AFTERNOON_FIRST_CHECK_LIMIT);
            return false;
        }

        // 检查是否均衡（差距不超过2）
        int diff = Math.abs(morningCount - afternoonCount);
        if (diff > 2) {
            log.warn("[首检均衡] 早班和中班首检数量差距 {} 超过2，不够均衡", diff);
            return false;
        }

        return true;
    }
}
