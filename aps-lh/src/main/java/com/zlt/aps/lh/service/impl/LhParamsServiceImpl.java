package com.zlt.aps.lh.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zlt.aps.lh.api.domain.entity.LhParams;
import com.zlt.aps.lh.mapper.LhParamsMapper;
import com.zlt.aps.lh.service.LhParamsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 硫化参数服务实现类
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
@Service
public class LhParamsServiceImpl implements LhParamsService {

    @Autowired
    private LhParamsMapper lhParamsMapper;

    /**
     * 参数缓存
     */
    private volatile Map<String, String> paramsCache;

    /**
     * 获取参数值
     *
     * @param paramCode 参数编码
     * @return 参数值
     */
    @Override
    public String getParamValue(String paramCode) {
        Map<String, String> cache = getParamsCache();
        return cache.get(paramCode);
    }

    /**
     * 获取参数值，带默认值
     *
     * @param paramCode    参数编码
     * @param defaultValue 默认值
     * @return 参数值
     */
    @Override
    public String getParamValue(String paramCode, String defaultValue) {
        String value = getParamValue(paramCode);
        return value != null ? value : defaultValue;
    }

    /**
     * 获取参数值并转换为整数
     *
     * @param paramCode    参数编码
     * @param defaultValue 默认值
     * @return 参数值
     */
    @Override
    public Integer getParamValueAsInt(String paramCode, Integer defaultValue) {
        String value = getParamValue(paramCode);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            log.warn("参数{}转换为整数失败，使用默认值{}", paramCode, defaultValue);
            return defaultValue;
        }
    }

    /**
     * 获取参数值并转换为BigDecimal
     *
     * @param paramCode    参数编码
     * @param defaultValue 默认值
     * @return 参数值
     */
    @Override
    public java.math.BigDecimal getParamValueAsDecimal(String paramCode, java.math.BigDecimal defaultValue) {
        String value = getParamValue(paramCode);
        if (value == null) {
            return defaultValue;
        }
        try {
            return new java.math.BigDecimal(value);
        } catch (NumberFormatException e) {
            log.warn("参数{}转换为BigDecimal失败，使用默认值{}", paramCode, defaultValue);
            return defaultValue;
        }
    }

    /**
     * 获取参数值并转换为布尔值
     *
     * @param paramCode    参数编码
     * @param defaultValue 默认值
     * @return 参数值
     */
    @Override
    public Boolean getParamValueAsBoolean(String paramCode, Boolean defaultValue) {
        String value = getParamValue(paramCode);
        if (value == null) {
            return defaultValue;
        }
        return "1".equals(value) || "true".equalsIgnoreCase(value) || "yes".equalsIgnoreCase(value);
    }

    /**
     * 刷新参数缓存
     */
    @Override
    public void refreshCache() {
        synchronized (this) {
            paramsCache = null;
            getParamsCache();
        }
    }

    /**
     * 获取所有参数
     *
     * @return 参数Map
     */
    @Override
    public Map<String, String> getAllParams() {
        return new HashMap<>(getParamsCache());
    }

    /**
     * 获取参数缓存
     *
     * @return 参数缓存
     */
    private Map<String, String> getParamsCache() {
        if (paramsCache == null) {
            synchronized (this) {
                if (paramsCache == null) {
                    paramsCache = loadParamsFromDB();
                }
            }
        }
        return paramsCache;
    }

    /**
     * 从数据库加载参数
     *
     * @return 参数Map
     */
    private Map<String, String> loadParamsFromDB() {
        Map<String, String> result = new HashMap<>();
        try {
            LambdaQueryWrapper<LhParams> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(LhParams::getEnabled, "1");
            List<LhParams> paramsList = lhParamsMapper.selectList(queryWrapper);
            
            if (!CollectionUtils.isEmpty(paramsList)) {
                for (LhParams params : paramsList) {
                    result.put(params.getParamCode(), params.getParamValue());
                }
            }
            log.info("加载硫化参数配置成功，共{}个参数", result.size());
        } catch (Exception e) {
            log.error("加载硫化参数配置失败", e);
        }
        return result;
    }
}
