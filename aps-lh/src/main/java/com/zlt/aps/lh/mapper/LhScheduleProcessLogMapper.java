package com.zlt.aps.lh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zlt.aps.lh.api.domain.entity.LhScheduleProcessLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

/**
 * 硫化排程处理日志Mapper接口
 *
 * @author 自动生成
 * @date 2026-03-23
 */
@Mapper
public interface LhScheduleProcessLogMapper extends BaseMapper<LhScheduleProcessLog> {

    /**
     * 根据批次号删除日志
     *
     * @param params 参数Map
     * @return 删除数量
     */
    int deleteByBatchNo(@Param("params") Map<String, Object> params);
}
