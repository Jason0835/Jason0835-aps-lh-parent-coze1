package com.zlt.aps.lh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zlt.aps.lh.api.domain.entity.LhUnscheduledResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

/**
 * 未排程结果Mapper接口
 *
 * @author 自动生成
 * @date 2026-03-23
 */
@Mapper
public interface LhUnscheduledResultMapper extends BaseMapper<LhUnscheduledResult> {

    /**
     * 根据工厂和日期删除未排产结果
     *
     * @param params 参数Map
     * @return 删除数量
     */
    int deleteByFactoryAndDate(@Param("params") Map<String, Object> params);
}
