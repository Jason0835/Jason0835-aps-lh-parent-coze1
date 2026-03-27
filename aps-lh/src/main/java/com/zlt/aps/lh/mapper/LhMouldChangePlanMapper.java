package com.zlt.aps.lh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zlt.aps.lh.api.domain.entity.LhMouldChangePlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

/**
 * 模具更换计划Mapper接口
 *
 * @author 自动生成
 * @date 2026-03-23
 */
@Mapper
public interface LhMouldChangePlanMapper extends BaseMapper<LhMouldChangePlan> {

    /**
     * 根据工厂和日期删除模具交替计划
     *
     * @param params 参数Map
     * @return 删除数量
     */
    int deleteByFactoryAndDate(@Param("params") Map<String, Object> params);
}
