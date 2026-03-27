package com.zlt.aps.lh.factory;

import com.zlt.aps.lh.api.strategy.IMachineMatchStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 机台匹配策略工厂
 * 
 * <p>负责创建和管理机台匹配策略实例</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
@Component
public class MachineMatchStrategyFactory {

    @Autowired
    private List<IMachineMatchStrategy> strategyList;

    /** 策略缓存 */
    private Map<String, IMachineMatchStrategy> strategyCache;

    /** 默认策略 */
    private static final String DEFAULT_STRATEGY = "MACHINE_MATCH_DEFAULT";

    @PostConstruct
    public void init() {
        strategyCache = new HashMap<>();
        
        if (strategyList != null) {
            for (IMachineMatchStrategy strategy : strategyList) {
                strategyCache.put(strategy.getStrategyCode(), strategy);
                log.info("注册机台匹配策略: {} - {}", strategy.getStrategyCode(), strategy.getStrategyName());
            }
        }
    }

    /**
     * 获取策略实例
     *
     * @param strategyCode 策略编码
     * @return 策略实例
     */
    public IMachineMatchStrategy getStrategy(String strategyCode) {
        IMachineMatchStrategy strategy = strategyCache.get(strategyCode);
        if (strategy == null) {
            return getDefaultStrategy();
        }
        return strategy;
    }

    /**
     * 获取默认策略
     *
     * @return 默认策略实例
     */
    public IMachineMatchStrategy getDefaultStrategy() {
        return strategyCache.get(DEFAULT_STRATEGY);
    }
}
