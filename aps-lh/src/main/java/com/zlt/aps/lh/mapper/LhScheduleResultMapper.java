package com.zlt.aps.lh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zlt.aps.lh.api.domain.entity.LhScheduleResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

/**
 * 硫化排程结果Mapper接口
 *
 * @author 自动生成
 * @date 2026-03-23
 */
@Mapper
public interface LhScheduleResultMapper extends BaseMapper<LhScheduleResult> {

    /**
     * 根据工厂和日期删除排程结果
     *
     * @param params 参数Map，包含factoryCode和scheduleDate
     * @return 删除数量
     */
    int deleteByFactoryAndDate(@Param("params") Map<String, Object> params);
}
