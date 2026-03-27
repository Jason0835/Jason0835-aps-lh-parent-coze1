package com.zlt.aps.lh.service;

import com.zlt.aps.lh.api.domain.entity.LhScheduleResult;
import com.zlt.aps.lh.api.dto.ScheduleContext;

import java.util.List;

/**
 * 前日排程调整服务接口
 * 
 * <p>S4.1 根据夜班完成情况调整当天早班/中班计划量</p>
 * <p>业务规则：</p>
 * <ul>
 *   <li>每日开工前，查看夜班实际生产完成情况</li>
 *   <li>对原定的早班、中班计划进行微调，以应对异常</li>
 *   <li>计算硫化剩余产量，去除前日硫化排程中已经收尾的SKU规格</li>
 *   <li>对于3天内有收尾的SKU，进行收尾标注</li>
 * </ul>
 *
 * @author zlt
 * @date 2026-03-24
 */
public interface PreviousScheduleAdjustService {

    /**
     * 复制并调整前日排程
     * 
     * @param context 排程上下文
     */
    void copyAndAdjust(ScheduleContext context);

    /**
     * 获取前日排程结果
     *
     * @param factoryCode 工厂编码
     * @param scheduleDate 排程日期
     * @return 前日排程结果列表
     */
    List<LhScheduleResult> getPreviousScheduleResults(String factoryCode, 
            java.util.Date scheduleDate);

    /**
     * 根据实际完成量调整计划
     *
     * @param previousResult 前日排程结果
     * @param actualFinishQty 实际完成量
     * @return 调整后的计划量
     */
    int adjustPlanQtyByActual(LhScheduleResult previousResult, int actualFinishQty);

    /**
     * 判断SKU是否已收尾
     *
     * @param previousResult 前日排程结果
     * @param actualFinishQty 实际完成量
     * @return true-已收尾, false-未收尾
     */
    boolean isSkuCompleted(LhScheduleResult previousResult, int actualFinishQty);
}
