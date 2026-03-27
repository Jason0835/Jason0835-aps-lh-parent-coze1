package com.zlt.aps.lh.factory;

import com.zlt.aps.lh.api.strategy.IScheduleStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 排产策略工厂
 * 
 * <p>负责创建和管理排产策略实例</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
@Component
public class ScheduleStrategyFactory {

    @Autowired
    private List<IScheduleStrategy> scheduleStrategyList;

    /** 策略缓存 - key: 策略编码, value: 策略实例 */
    private Map<String, IScheduleStrategy> strategyCache;

    /**
     * 初始化策略缓存
     */
    @PostConstruct
    public void init() {
        strategyCache = new HashMap<>();
        
        if (scheduleStrategyList != null) {
            for (IScheduleStrategy strategy : scheduleStrategyList) {
                strategyCache.put(strategy.getStrategyCode(), strategy);
                log.info("注册排产策略: {} - {}", strategy.getStrategyCode(), strategy.getStrategyName());
            }
        }
    }

    /**
     * 根据策略编码获取策略实例
     *
     * @param strategyCode 策略编码
     * @return 策略实例
     */
    public IScheduleStrategy getStrategy(String strategyCode) {
        IScheduleStrategy strategy = strategyCache.get(strategyCode);
        if (strategy == null) {
            log.warn("未找到排产策略: {}", strategyCode);
        }
        return strategy;
    }

    /**
     * 根据排程类型获取策略实例
     *
     * @param scheduleType 排程类型
     * @return 策略实例
     */
    public IScheduleStrategy getStrategyByType(String scheduleType) {
        for (IScheduleStrategy strategy : strategyCache.values()) {
            if (strategy.support(scheduleType)) {
                return strategy;
            }
        }
        return null;
    }

    /**
     * 获取所有策略
     *
     * @return 策略列表
     */
    public List<IScheduleStrategy> getAllStrategies() {
        return scheduleStrategyList;
    }
}
