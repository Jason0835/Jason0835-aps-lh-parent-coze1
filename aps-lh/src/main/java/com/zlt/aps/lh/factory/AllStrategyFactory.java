package com.zlt.aps.lh.factory;

import com.zlt.aps.lh.api.strategy.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 策略工厂总入口
 * 
 * <p>统一管理所有策略的获取</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
@Component
public class AllStrategyFactory {

    @Autowired
    private ScheduleStrategyFactory scheduleStrategyFactory;

    @Autowired
    private MachineMatchStrategyFactory machineMatchStrategyFactory;

    @Autowired
    private List<IPriorityStrategy> priorityStrategyList;

    @Autowired
    private List<IFirstCheckBalanceStrategy> firstCheckStrategyList;

    @Autowired
    private List<IMouldChangeBalanceStrategy> mouldChangeStrategyList;

    @Autowired
    private List<ICapacityCalculateStrategy> capacityStrategyList;

    private Map<String, IPriorityStrategy> priorityStrategyCache;
    private Map<String, IFirstCheckBalanceStrategy> firstCheckStrategyCache;
    private Map<String, IMouldChangeBalanceStrategy> mouldChangeStrategyCache;
    private Map<String, ICapacityCalculateStrategy> capacityStrategyCache;

    @PostConstruct
    public void init() {
        // 初始化优先级策略缓存
        priorityStrategyCache = new HashMap<>();
        if (priorityStrategyList != null) {
            for (IPriorityStrategy strategy : priorityStrategyList) {
                priorityStrategyCache.put(strategy.getStrategyCode(), strategy);
            }
        }

        // 初始化首检均衡策略缓存
        firstCheckStrategyCache = new HashMap<>();
        if (firstCheckStrategyList != null) {
            for (IFirstCheckBalanceStrategy strategy : firstCheckStrategyList) {
                firstCheckStrategyCache.put(strategy.getStrategyCode(), strategy);
            }
        }

        // 初始化换模均衡策略缓存
        mouldChangeStrategyCache = new HashMap<>();
        if (mouldChangeStrategyList != null) {
            for (IMouldChangeBalanceStrategy strategy : mouldChangeStrategyList) {
                mouldChangeStrategyCache.put(strategy.getStrategyCode(), strategy);
            }
        }

        // 初始化产能计算策略缓存
        capacityStrategyCache = new HashMap<>();
        if (capacityStrategyList != null) {
            for (ICapacityCalculateStrategy strategy : capacityStrategyList) {
                capacityStrategyCache.put(strategy.getStrategyCode(), strategy);
            }
        }

        log.info("策略工厂初始化完成");
    }

    /**
     * 获取排产策略
     */
    public IScheduleStrategy getScheduleStrategy(String strategyCode) {
        return scheduleStrategyFactory.getStrategy(strategyCode);
    }

    /**
     * 根据排程类型获取排产策略
     */
    public IScheduleStrategy getScheduleStrategyByType(String scheduleType) {
        return scheduleStrategyFactory.getStrategyByType(scheduleType);
    }

    /**
     * 获取机台匹配策略
     */
    public IMachineMatchStrategy getMachineMatchStrategy(String strategyCode) {
        return machineMatchStrategyFactory.getStrategy(strategyCode);
    }

    /**
     * 获取优先级策略
     */
    public IPriorityStrategy getPriorityStrategy(String strategyCode) {
        return priorityStrategyCache.get(strategyCode);
    }

    /**
     * 获取首检均衡策略
     */
    public IFirstCheckBalanceStrategy getFirstCheckStrategy(String strategyCode) {
        return firstCheckStrategyCache.get(strategyCode);
    }

    /**
     * 获取换模均衡策略
     */
    public IMouldChangeBalanceStrategy getMouldChangeStrategy(String strategyCode) {
        return mouldChangeStrategyCache.get(strategyCode);
    }

    /**
     * 获取产能计算策略
     */
    public ICapacityCalculateStrategy getCapacityStrategy(String strategyCode) {
        return capacityStrategyCache.get(strategyCode);
    }
}
