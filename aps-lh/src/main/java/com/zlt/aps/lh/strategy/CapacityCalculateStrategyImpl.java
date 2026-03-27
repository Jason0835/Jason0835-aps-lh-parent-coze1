package com.zlt.aps.lh.strategy;

import com.zlt.aps.lh.api.domain.entity.LhMachineInfo;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;
import com.zlt.aps.lh.api.strategy.ICapacityCalculateStrategy;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 产能计算策略实现
 * 
 * <p>实现各种产能计算逻辑</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Component
public class CapacityCalculateStrategyImpl implements ICapacityCalculateStrategy {

    /** 每班小时数 */
    private static final int SHIFT_HOURS = 8;
    
    /** 每天班次数 */
    private static final int SHIFTS_PER_DAY = 3;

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
            return 0;
        }
        
        // 班次时间(秒)
        int shiftSeconds = SHIFT_HOURS * 3600;
        
        // 非生产作业时间(秒) - 如首检、换模等
        int nonProductionSeconds = getNonProductionTime(context, skuInfo, machine, shiftCode);
        
        // 可用时间(秒)
        int availableSeconds = shiftSeconds - nonProductionSeconds;
        if (availableSeconds <= 0) {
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
        
        for (int shiftCode = 1; shiftCode <= SHIFTS_PER_DAY; shiftCode++) {
            dailyCapacity += calculateShiftCapacity(context, skuInfo, machine, shiftCode);
        }
        
        return dailyCapacity;
    }

    @Override
    public int calculateEightShiftCapacity(ScheduleContext context, SkuScheduleInfo skuInfo,
            LhMachineInfo machine) {
        // 8班产能 = 单班产能 * 8
        int shiftCapacity = calculateShiftCapacity(context, skuInfo, machine, 2); // 使用早班计算
        return shiftCapacity * 8;
    }

    @Override
    public Map<Integer, Integer> distributeToShifts(ScheduleContext context, SkuScheduleInfo skuInfo,
            LhMachineInfo machine, int totalPlanQty) {
        Map<Integer, Integer> shiftPlanMap = new HashMap<>();
        
        int remainingQty = totalPlanQty;
        
        // 按夜班->早班->中班的顺序分配
        int[] shiftOrder = {1, 2, 3}; // 夜班、早班、中班
        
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

    /**
     * 获取非生产作业时间
     */
    private int getNonProductionTime(ScheduleContext context, SkuScheduleInfo skuInfo,
            LhMachineInfo machine, int shiftCode) {
        int nonProductionSeconds = 0;
        
        // 首检时间
        if (needFirstCheck(context, skuInfo, shiftCode)) {
            nonProductionSeconds += 3600; // 1小时
        }
        
        // 换模时间(含预热)
        if (needMouldChange(context, skuInfo, shiftCode)) {
            nonProductionSeconds += 4 * 3600; // 4小时
        }
        
        return nonProductionSeconds;
    }

    /**
     * 获取班次结束时间(小时)
     */
    private int getShiftEndHour(int shiftCode) {
        switch (shiftCode) {
            case 1: return 6;  // 夜班结束
            case 2: return 14; // 早班结束
            case 3: return 22; // 中班结束
            default: return 14;
        }
    }

    /**
     * 是否需要首检
     */
    private boolean needFirstCheck(ScheduleContext context, SkuScheduleInfo skuInfo, int shiftCode) {
        // TODO: 实现首检判断逻辑
        return false;
    }

    /**
     * 是否需要换模
     */
    private boolean needMouldChange(ScheduleContext context, SkuScheduleInfo skuInfo, int shiftCode) {
        // TODO: 实现换模判断逻辑
        return false;
    }
}
