package com.zlt.aps.lh.service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 硫化参数服务接口
 *
 * @author zlt
 * @date 2026-03-23
 */
public interface LhParamsService {

    /**
     * 获取参数值
     *
     * @param paramCode 参数编码
     * @return 参数值
     */
    String getParamValue(String paramCode);

    /**
     * 获取参数值，带默认值
     *
     * @param paramCode    参数编码
     * @param defaultValue 默认值
     * @return 参数值
     */
    String getParamValue(String paramCode, String defaultValue);

    /**
     * 获取参数值并转换为整数
     *
     * @param paramCode    参数编码
     * @param defaultValue 默认值
     * @return 参数值
     */
    Integer getParamValueAsInt(String paramCode, Integer defaultValue);

    /**
     * 获取参数值并转换为BigDecimal
     *
     * @param paramCode    参数编码
     * @param defaultValue 默认值
     * @return 参数值
     */
    BigDecimal getParamValueAsDecimal(String paramCode, BigDecimal defaultValue);

    /**
     * 获取参数值并转换为布尔值
     *
     * @param paramCode    参数编码
     * @param defaultValue 默认值
     * @return 参数值
     */
    Boolean getParamValueAsBoolean(String paramCode, Boolean defaultValue);

    /**
     * 刷新参数缓存
     */
    void refreshCache();

    /**
     * 获取所有参数
     *
     * @return 参数Map
     */
    Map<String, String> getAllParams();
}
