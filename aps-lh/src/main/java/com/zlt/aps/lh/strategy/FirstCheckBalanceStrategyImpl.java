package com.zlt.aps.lh.strategy;

import com.zlt.aps.lh.api.dto.FirstCheckCounter;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.SkuScheduleInfo;
import com.zlt.aps.lh.api.enums.MouldChangeTypeEnum;
import com.zlt.aps.lh.api.strategy.IFirstCheckBalanceStrategy;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 首检均衡策略实现
 * 
 * <p>实现首检任务的均衡分配</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Component
public class FirstCheckBalanceStrategyImpl implements IFirstCheckBalanceStrategy {

    /** 换模时长(小时) */
    private static final double MOULD_CHANGE_HOURS = 4.0;
    
    /** 首检时长(小时) */
    private static final double FIRST_CHECK_HOURS = 1.0;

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
        
        return firstCheckTasks;
    }

    @Override
    public void assignToShifts(ScheduleContext context, List<SkuScheduleInfo> firstCheckTasks,
            FirstCheckCounter counter) {
        if (firstCheckTasks == null || firstCheckTasks.isEmpty()) {
            return;
        }
        
        for (SkuScheduleInfo skuInfo : firstCheckTasks) {
            // 获取推荐班次(操作数少的班次优先)
            int recommendedShift = counter.getRecommendedShift();
            
            // 检查中班时间窗口是否可用
            if (recommendedShift == 3 && !isAfternoonWindowAvailable(context, 
                    MOULD_CHANGE_HOURS + FIRST_CHECK_HOURS)) {
                recommendedShift = 2; // 顺延到次日早班
            }
            
            // 更新计数器
            counter.incrementByShift(recommendedShift);
            
            // 设置首检完成时间
            Date endTime = calculateFirstCheckEndTime(context, skuInfo, recommendedShift);
            skuInfo.setProductionStartTime(endTime);
        }
    }

    @Override
    public Date calculateFirstCheckEndTime(ScheduleContext context, SkuScheduleInfo skuInfo, 
            int shiftCode) {
        if (skuInfo.getProductionStartTime() == null) {
            return null;
        }
        
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(skuInfo.getProductionStartTime());
        
        // 加上首检时长
        calendar.add(Calendar.HOUR, (int) FIRST_CHECK_HOURS);
        
        return calendar.getTime();
    }

    @Override
    public boolean isAfternoonWindowAvailable(ScheduleContext context, double requiredHours) {
        // 中班时间窗口: 14:00 - 20:00 = 6小时
        double windowHours = 6.0;
        return windowHours >= requiredHours;
    }

    /**
     * 判断是否需要首检
     */
    private boolean needFirstCheck(ScheduleContext context, SkuScheduleInfo skuInfo) {
        // 换模需要首检
        if (Boolean.TRUE.equals(skuInfo.getScheduled())) {
            // 检查是否是换模类型
            // TODO: 根据实际情况判断
            return true;
        }
        
        return false;
    }
}
