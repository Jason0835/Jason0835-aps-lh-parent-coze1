package com.zlt.aps.lh.service;

import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.ScheduleRequestDTO;
import com.zlt.aps.lh.api.dto.ShiftConfig;

import java.util.Date;
import java.util.List;

/**
 * 硫化排程执行服务接口
 * 
 * <p>实现硫化排程的核心业务逻辑，包括S4.1-S4.6各步骤</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
public interface ScheduleExecuteService {

    /**
     * S4.1 前置校验与数据清理
     * 
     * <p>步骤：</p>
     * <ul>
     *   <li>1. 选择排程日期（默认T+2日）</li>
     *   <li>2. 校验MES下发状态（已下发则禁止排程）</li>
     *   <li>3. 校验是否正在排程（防止重复排程）</li>
     *   <li>4. 删除旧排程数据</li>
     *   <li>5. 清理旧日志</li>
     * </ul>
     *
     * @param context 排程上下文
     * @return 校验是否通过
     */
    boolean preCheck(ScheduleContext context);

    /**
     * S4.2 基础数据初始化
     * 
     * <p>步骤：</p>
     * <ul>
     *   <li>1. 加载各类基础数据</li>
     *   <li>2. 完整性校验</li>
     *   <li>3. 一致性校验</li>
     *   <li>4. 初始化计数器</li>
     *   <li>5. 生成班次配置</li>
     * </ul>
     *
     * @param context 排程上下文
     * @param request 排程请求
     * @return 初始化是否成功
     */
    boolean initData(ScheduleContext context, ScheduleRequestDTO request);

    /**
     * S4.3 排程调整与SKU归集
     * 
     * <p>步骤：</p>
     * <ul>
     *   <li>1. 复制前日排程，修正产量差额</li>
     *   <li>2. 按结构归集SKU</li>
     *   <li>3. 计算硫化余量</li>
     *   <li>4. 标记SKU状态（收尾/常规）</li>
     *   <li>5. 区分续作和新增SKU</li>
     * </ul>
     *
     * @param context 排程上下文
     * @return 调整是否成功
     */
    boolean adjustAndGroup(ScheduleContext context);

    /**
     * S4.4 续作规格排产
     * 
     * <p>步骤：</p>
     * <ul>
     *   <li>1. 换活字块排产</li>
     *   <li>2. 续作收尾判定</li>
     *   <li>3. 班次计量分配</li>
     *   <li>4. 胎胚库存调整</li>
     *   <li>5. 降模排产处理</li>
     * </ul>
     *
     * @param context 排程上下文
     * @return 排产是否成功
     */
    boolean scheduleContinue(ScheduleContext context);

    /**
     * S4.5 新增规格排产
     * 
     * <p>步骤：</p>
     * <ul>
     *   <li>1. 按优先级排序新增SKU</li>
     *   <li>2. 筛选可用机台</li>
     *   <li>3. 匹配模具/胶囊</li>
     *   <li>4. 换模次数均衡校验</li>
     *   <li>5. 首检均衡分配</li>
     *   <li>6. 计算开产时间</li>
     *   <li>7. 分配计划量到班次</li>
     * </ul>
     *
     * @param context 排程上下文
     * @return 排产是否成功
     */
    boolean scheduleNew(ScheduleContext context);

    /**
     * S4.6 结果校验与发布保存
     * 
     * <p>步骤：</p>
     * <ul>
     *   <li>1. 排程后置校验</li>
     *   <li>2. 生成模具交替计划</li>
     *   <li>3. 生成批次号和工单号</li>
     *   <li>4. 设置为未发布状态</li>
     *   <li>5. 保存排程结果</li>
     *   <li>6. 保存未排产结果</li>
     *   <li>7. 保存模具交替计划</li>
     *   <li>8. 保存日志</li>
     * </ul>
     *
     * @param context 排程上下文
     * @return 保存是否成功
     */
    boolean validateAndSave(ScheduleContext context);

    /**
     * 执行完整的排程流程
     *
     * @param request 排程请求
     * @return 排程上下文
     */
    ScheduleContext executeFullSchedule(ScheduleRequestDTO request);
}
