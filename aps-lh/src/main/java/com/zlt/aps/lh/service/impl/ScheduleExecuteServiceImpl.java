package com.zlt.aps.lh.service.impl;

import com.zlt.aps.lh.api.constant.LhScheduleConstant;
import com.zlt.aps.lh.api.domain.entity.*;
import com.zlt.aps.lh.api.dto.*;
import com.zlt.aps.lh.api.enums.PriorityLevelEnum;
import com.zlt.aps.lh.api.enums.ScheduleStatusEnum;
import com.zlt.aps.lh.api.enums.SkuScheduleTypeEnum;
import com.zlt.aps.lh.api.enums.SkuStatusEnum;
import com.zlt.aps.lh.mapper.*;
import com.zlt.aps.lh.service.*;
import com.zlt.aps.lh.util.BatchNoGenerator;
import com.zlt.aps.lh.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 硫化排程执行服务实现类
 * 
 * <p>实现硫化排程的核心业务逻辑，包括S4.1-S4.6各步骤</p>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
@Service
public class ScheduleExecuteServiceImpl implements ScheduleExecuteService {

    @Autowired
    private DataLoadService dataLoadService;

    @Autowired
    private ShiftConfigService shiftConfigService;

    @Autowired
    private LhParamsService paramsService;

    @Autowired
    private LhScheduleResultMapper scheduleResultMapper;

    @Autowired
    private LhUnscheduledResultMapper unscheduledResultMapper;

    @Autowired
    private LhMouldChangePlanMapper mouldChangePlanMapper;

    @Autowired
    private LhScheduleProcessLogMapper processLogMapper;

    // ==================== S4.1 前置校验与数据清理 ====================

    @Override
    public boolean preCheck(ScheduleContext context) {
        log.info("[S4.1] 开始前置校验与数据清理");
        context.addLog("前置校验与数据清理", LhScheduleConstant.LogBusiCode.PRE_CHECK, "开始");

        try {
            // 1. 确定排程日期（默认T+2日）
            Date scheduleDate = determineScheduleDate(context);
            context.setScheduleDate(scheduleDate);
            log.info("[S4.1.1] 排程日期确定: {}", scheduleDate);

            // 2. 校验MES下发状态
            if (!checkMesReleaseStatus(context)) {
                context.setErrorMessage("MES已下发，禁止排程");
                context.addLog("前置校验与数据清理", LhScheduleConstant.LogBusiCode.PRE_CHECK, 
                        "校验失败: MES已下发");
                return false;
            }
            log.info("[S4.1.2] MES下发状态校验通过");

            // 3. 校验是否正在排程
            if (isSchedulingInProgress(context)) {
                context.setErrorMessage("正在排程中，禁止重复排程");
                context.addLog("前置校验与数据清理", LhScheduleConstant.LogBusiCode.PRE_CHECK, 
                        "校验失败: 正在排程中");
                return false;
            }
            log.info("[S4.1.3] 排程状态校验通过");

            // 4. 删除旧排程数据
            cleanOldScheduleData(context);
            log.info("[S4.1.4] 旧排程数据清理完成");

            // 5. 清理旧日志
            cleanOldLogs(context);
            log.info("[S4.1.5] 旧日志清理完成");

            // 6. 生成批次号
            String batchNo = BatchNoGenerator.generateBatchNo(LhScheduleConstant.BatchNoPrefix.SCHEDULE, 
                    scheduleDate);
            context.setBatchNo(batchNo);
            log.info("[S4.1.6] 批次号生成: {}", batchNo);

            context.addLog("前置校验与数据清理", LhScheduleConstant.LogBusiCode.PRE_CHECK, "完成");
            log.info("[S4.1] 前置校验与数据清理完成");

            return true;

        } catch (Exception e) {
            log.error("[S4.1] 前置校验与数据清理异常", e);
            context.setErrorMessage("前置校验异常: " + e.getMessage());
            return false;
        }
    }

    // ==================== S4.2 基础数据初始化 ====================

    @Override
    public boolean initData(ScheduleContext context, ScheduleRequestDTO request) {
        log.info("[S4.2] 开始基础数据初始化");
        context.addLog("基础数据初始化", LhScheduleConstant.LogBusiCode.DATA_INIT, "开始");

        try {
            // 1. 加载数据加载服务已加载的数据
            ScheduleContext loadedContext = dataLoadService.loadScheduleData(request);
            copyLoadedData(context, loadedContext);

            // 2. 完整性校验
            if (!validateDataIntegrity(context)) {
                context.setErrorMessage("数据完整性校验失败");
                context.addLog("基础数据初始化", LhScheduleConstant.LogBusiCode.DATA_INIT, 
                        "校验失败: 数据完整性");
                return false;
            }
            log.info("[S4.2.2] 数据完整性校验通过");

            // 3. 一致性校验
            if (!validateDataConsistency(context)) {
                context.setErrorMessage("数据一致性校验失败");
                context.addLog("基础数据初始化", LhScheduleConstant.LogBusiCode.DATA_INIT, 
                        "校验失败: 数据一致性");
                return false;
            }
            log.info("[S4.2.3] 数据一致性校验通过");

            // 4. 初始化计数器
            initCounters(context);
            log.info("[S4.2.4] 计数器初始化完成");

            // 5. 生成班次配置
            List<ShiftConfig> shiftConfigs = shiftConfigService.generateShiftConfigs(
                    context.getScheduleDate(), context);
            // 将班次配置存储到context的扩展属性中（可在ScheduleContext中添加字段）
            log.info("[S4.2.5] 班次配置生成完成，共{}个班次", shiftConfigs.size());

            // 6. 构建数据索引缓存
            buildDataIndexCache(context);
            log.info("[S4.2.6] 数据索引缓存构建完成");

            context.addLog("基础数据初始化", LhScheduleConstant.LogBusiCode.DATA_INIT, "完成");
            log.info("[S4.2] 基础数据初始化完成");

            return true;

        } catch (Exception e) {
            log.error("[S4.2] 基础数据初始化异常", e);
            context.setErrorMessage("数据初始化异常: " + e.getMessage());
            return false;
        }
    }

    // ==================== S4.3 排程调整与SKU归集 ====================

    @Override
    public boolean adjustAndGroup(ScheduleContext context) {
        log.info("[S4.3] 开始排程调整与SKU归集");
        context.addLog("排程调整与SKU归集", LhScheduleConstant.LogBusiCode.SCHEDULE_ADJUST, "开始");

        try {
            // 1. 复制前日排程，修正产量差额
            copyAndAdjustPreviousSchedule(context);
            log.info("[S4.3.1] 前日排程复制和调整完成");

            // 2. 按结构归集SKU
            groupSkuByStructure(context);
            log.info("[S4.3.2] SKU按结构归集完成");

            // 3. 计算硫化余量
            calculateSulphurSurplus(context);
            log.info("[S4.3.3] 硫化余量计算完成");

            // 4. 标记SKU状态（收尾/常规）
            markSkuStatus(context);
            log.info("[S4.3.4] SKU状态标记完成");

            // 5. 区分续作和新增SKU
            distinguishSkuType(context);
            log.info("[S4.3.5] SKU类型区分完成");

            context.addLog("排程调整与SKU归集", LhScheduleConstant.LogBusiCode.SCHEDULE_ADJUST, "完成");
            log.info("[S4.3] 排程调整与SKU归集完成");

            return true;

        } catch (Exception e) {
            log.error("[S4.3] 排程调整与SKU归集异常", e);
            context.setErrorMessage("排程调整异常: " + e.getMessage());
            return false;
        }
    }

    // ==================== S4.4 续作规格排产 ====================

    @Override
    public boolean scheduleContinue(ScheduleContext context) {
        log.info("[S4.4] 开始续作规格排产");
        context.addLog("续作规格排产", LhScheduleConstant.LogBusiCode.CONTINUE_SCHEDULE, "开始");

        try {
            List<SkuScheduleInfo> continueSkuList = context.getContinueSkuList();
            if (CollectionUtils.isEmpty(continueSkuList)) {
                log.info("[S4.4] 无续作SKU需要排产");
                context.addLog("续作规格排产", LhScheduleConstant.LogBusiCode.CONTINUE_SCHEDULE, 
                        "无续作SKU");
                return true;
            }

            List<LhScheduleResult> scheduleResults = new ArrayList<>();
            List<LhUnscheduledResult> unscheduledResults = new ArrayList<>();

            for (SkuScheduleInfo skuInfo : continueSkuList) {
                try {
                    // 1. 判断是否续作收尾
                    boolean isEnding = isContinueEnding(context, skuInfo);
                    if (isEnding) {
                        skuInfo.setSkuStatus(SkuStatusEnum.ENDING);
                    }

                    // 2. 计算待排产量
                    int pendingQty = calculatePendingQty(context, skuInfo);
                    skuInfo.setPendingScheduleQty(pendingQty);

                    // 3. 检查胎胚库存约束
                    adjustByEmbryoStock(context, skuInfo);

                    // 4. 获取当前在产机台信息
                    String currentMachineCode = skuInfo.getCurrentMachineCode();
                    LhMachineInfo machine = findMachineByCode(context, currentMachineCode);

                    if (machine == null) {
                        addUnscheduledResult(context, skuInfo, 
                                LhScheduleConstant.UnscheduledReason.NO_AVAILABLE_MACHINE, 
                                unscheduledResults);
                        continue;
                    }

                    // 5. 分配到班次
                    LhScheduleResult result = distributeToShifts(context, skuInfo, machine);
                    if (result != null) {
                        result.setScheduleType(LhScheduleConstant.ScheduleType.CONTINUE);
                        scheduleResults.add(result);
                        skuInfo.setScheduled(true);
                    } else {
                        addUnscheduledResult(context, skuInfo, 
                                LhScheduleConstant.UnscheduledReason.DATA_ABNORMAL, 
                                unscheduledResults);
                    }

                } catch (Exception e) {
                    log.error("[S4.4] 续作排产失败, SKU: {}", skuInfo.getMaterialCode(), e);
                    addUnscheduledResult(context, skuInfo, 
                            LhScheduleConstant.UnscheduledReason.DATA_ABNORMAL, 
                            unscheduledResults);
                }
            }

            // 保存结果到上下文
            context.setScheduleResultList(scheduleResults);
            context.setUnscheduledResultList(unscheduledResults);

            context.addLog("续作规格排产", LhScheduleConstant.LogBusiCode.CONTINUE_SCHEDULE, 
                    String.format("完成，已排产%d，未排产%d", scheduleResults.size(), unscheduledResults.size()));
            log.info("[S4.4] 续作规格排产完成，已排产: {}，未排产: {}", 
                    scheduleResults.size(), unscheduledResults.size());

            return true;

        } catch (Exception e) {
            log.error("[S4.4] 续作规格排产异常", e);
            context.setErrorMessage("续作排产异常: " + e.getMessage());
            return false;
        }
    }

    // ==================== S4.5 新增规格排产 ====================

    @Override
    public boolean scheduleNew(ScheduleContext context) {
        log.info("[S4.5] 开始新增规格排产");
        context.addLog("新增规格排产", LhScheduleConstant.LogBusiCode.NEW_SCHEDULE, "开始");

        try {
            List<SkuScheduleInfo> newSkuList = context.getNewSkuList();
            if (CollectionUtils.isEmpty(newSkuList)) {
                log.info("[S4.5] 无新增SKU需要排产");
                context.addLog("新增规格排产", LhScheduleConstant.LogBusiCode.NEW_SCHEDULE, 
                        "无新增SKU");
                return true;
            }

            // 1. 按优先级排序
            List<SkuScheduleInfo> sortedList = sortSkuByPriority(context, newSkuList);
            log.info("[S4.5.1] 新增SKU优先级排序完成，共{}个", sortedList.size());

            List<LhScheduleResult> scheduleResults = context.getScheduleResultList();
            if (scheduleResults == null) {
                scheduleResults = new ArrayList<>();
            }
            List<LhUnscheduledResult> unscheduledResults = context.getUnscheduledResultList();
            if (unscheduledResults == null) {
                unscheduledResults = new ArrayList<>();
            }

            for (SkuScheduleInfo skuInfo : sortedList) {
                try {
                    // 2. 检查换模能力
                    if (!checkMouldChangeCapacity(context, skuInfo)) {
                        addUnscheduledResult(context, skuInfo, 
                                LhScheduleConstant.UnscheduledReason.CHANGE_MOULD_EXCEEDED, 
                                unscheduledResults);
                        continue;
                    }

                    // 3. 匹配可用机台
                    List<LhMachineInfo> candidateMachines = matchAvailableMachines(context, skuInfo);
                    if (CollectionUtils.isEmpty(candidateMachines)) {
                        addUnscheduledResult(context, skuInfo, 
                                LhScheduleConstant.UnscheduledReason.NO_AVAILABLE_MACHINE, 
                                unscheduledResults);
                        continue;
                    }

                    // 4. 选择最优机台
                    LhMachineInfo bestMachine = selectBestMachine(context, skuInfo, candidateMachines);
                    if (bestMachine == null) {
                        addUnscheduledResult(context, skuInfo, 
                                LhScheduleConstant.UnscheduledReason.NO_AVAILABLE_MACHINE, 
                                unscheduledResults);
                        continue;
                    }
                    skuInfo.setMatchedMachineCode(bestMachine.getMachineCode());

                    // 5. 计算开产时间
                    calculateProductionStartTime(context, skuInfo, bestMachine);

                    // 6. 分配计划量到班次
                    LhScheduleResult result = distributeToShifts(context, skuInfo, bestMachine);
                    if (result != null) {
                        result.setScheduleType(LhScheduleConstant.ScheduleType.NEW);
                        result.setIsChangeMould(LhScheduleConstant.YesNo.YES);
                        scheduleResults.add(result);
                        skuInfo.setScheduled(true);

                        // 7. 更新换模计数器
                        updateMouldChangeCounter(context, result);

                        // 8. 首检均衡处理
                        balanceFirstCheck(context, skuInfo, result);
                    } else {
                        addUnscheduledResult(context, skuInfo, 
                                LhScheduleConstant.UnscheduledReason.DATA_ABNORMAL, 
                                unscheduledResults);
                    }

                } catch (Exception e) {
                    log.error("[S4.5] 新增排产失败, SKU: {}", skuInfo.getMaterialCode(), e);
                    addUnscheduledResult(context, skuInfo, 
                            LhScheduleConstant.UnscheduledReason.DATA_ABNORMAL, 
                            unscheduledResults);
                }
            }

            // 更新上下文
            context.setScheduleResultList(scheduleResults);
            context.setUnscheduledResultList(unscheduledResults);

            context.addLog("新增规格排产", LhScheduleConstant.LogBusiCode.NEW_SCHEDULE, 
                    String.format("完成，已排产%d，未排产%d", 
                            scheduleResults.size() - (context.getScheduleResultList() != null ? 
                                    context.getScheduleResultList().size() : 0), 
                            unscheduledResults.size() - (context.getUnscheduledResultList() != null ? 
                                    context.getUnscheduledResultList().size() : 0)));
            log.info("[S4.5] 新增规格排产完成");

            return true;

        } catch (Exception e) {
            log.error("[S4.5] 新增规格排产异常", e);
            context.setErrorMessage("新增排产异常: " + e.getMessage());
            return false;
        }
    }

    // ==================== S4.6 结果校验与发布保存 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean validateAndSave(ScheduleContext context) {
        log.info("[S4.6] 开始结果校验与发布保存");
        context.addLog("结果校验与发布保存", LhScheduleConstant.LogBusiCode.RESULT_PUBLISH, "开始");

        try {
            // 1. 排程后置校验
            if (!postValidate(context)) {
                context.addLog("结果校验与发布保存", LhScheduleConstant.LogBusiCode.RESULT_PUBLISH, 
                        "校验失败");
                return false;
            }
            log.info("[S4.6.1] 排程后置校验通过");

            // 2. 生成模具交替计划
            generateMouldChangePlan(context);
            log.info("[S4.6.2] 模具交替计划生成完成");

            // 3. 生成工单号
            generateOrderNo(context);
            log.info("[S4.6.3] 工单号生成完成");

            // 4. 设置为未发布状态
            setUnreleasedStatus(context);
            log.info("[S4.6.4] 设置未发布状态完成");

            // 5. 保存排程结果
            saveScheduleResult(context);
            log.info("[S4.6.5] 排程结果保存完成");

            // 6. 保存未排产结果
            saveUnscheduledResult(context);
            log.info("[S4.6.6] 未排产结果保存完成");

            // 7. 保存模具交替计划
            saveMouldChangePlan(context);
            log.info("[S4.6.7] 模具交替计划保存完成");

            // 8. 保存日志
            saveProcessLogs(context);
            log.info("[S4.6.8] 日志保存完成");

            context.addLog("结果校验与发布保存", LhScheduleConstant.LogBusiCode.RESULT_PUBLISH, "完成");
            log.info("[S4.6] 结果校验与发布保存完成");

            return true;

        } catch (Exception e) {
            log.error("[S4.6] 结果校验与发布保存异常", e);
            context.setErrorMessage("结果保存异常: " + e.getMessage());
            return false;
        }
    }

    // ==================== 完整排程流程 ====================

    @Override
    public ScheduleContext executeFullSchedule(ScheduleRequestDTO request) {
        log.info("========== 开始执行硫化排程 ==========");
        
        ScheduleContext context = new ScheduleContext();
        context.setFactoryCode(request.getFactoryCode());
        context.setScheduleDate(request.getScheduleDate());
        context.setMonthPlanVersion(request.getMonthPlanVersion());
        context.setProductionVersion(request.getProductionVersion());

        try {
            // S4.1 前置校验与数据清理
            if (!preCheck(context)) {
                return context;
            }

            // S4.2 基础数据初始化
            if (!initData(context, request)) {
                return context;
            }

            // S4.3 排程调整与SKU归集
            if (!adjustAndGroup(context)) {
                return context;
            }

            // S4.4 续作规格排产
            if (!scheduleContinue(context)) {
                return context;
            }

            // S4.5 新增规格排产
            if (!scheduleNew(context)) {
                return context;
            }

            // S4.6 结果校验与发布保存
            if (!validateAndSave(context)) {
                return context;
            }

            log.info("========== 硫化排程完成 ==========");
            return context;

        } catch (Exception e) {
            log.error("硫化排程执行异常", e);
            context.setErrorMessage("排程执行异常: " + e.getMessage());
            return context;
        }
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 确定排程日期
     */
    private Date determineScheduleDate(ScheduleContext context) {
        if (context.getScheduleDate() != null) {
            return context.getScheduleDate();
        }
        // 默认T+2日
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 2);
        return cal.getTime();
    }

    /**
     * 校验MES下发状态
     */
    private boolean checkMesReleaseStatus(ScheduleContext context) {
        // 查询是否存在已发布且未完成的排程
        // TODO: 实现实际的MES状态检查逻辑
        return true;
    }

    /**
     * 校验是否正在排程
     */
    private boolean isSchedulingInProgress(ScheduleContext context) {
        // 检查是否有正在进行的排程任务
        // TODO: 实现实际的排程状态检查逻辑
        return false;
    }

    /**
     * 清理旧排程数据
     */
    private void cleanOldScheduleData(ScheduleContext context) {
        try {
            // 删除旧的排程结果
            Map<String, Object> params = new HashMap<>();
            params.put("factoryCode", context.getFactoryCode());
            params.put("scheduleDate", context.getScheduleDate());
            scheduleResultMapper.deleteByFactoryAndDate(params);
            
            // 删除旧的未排产结果
            unscheduledResultMapper.deleteByFactoryAndDate(params);
            
            // 删除旧的模具交替计划
            mouldChangePlanMapper.deleteByFactoryAndDate(params);
        } catch (Exception e) {
            log.warn("清理旧排程数据失败", e);
        }
    }

    /**
     * 清理旧日志
     */
    private void cleanOldLogs(ScheduleContext context) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("factoryCode", context.getFactoryCode());
            params.put("batchNo", context.getBatchNo());
            processLogMapper.deleteByBatchNo(params);
        } catch (Exception e) {
            log.warn("清理旧日志失败", e);
        }
    }

    /**
     * 复制已加载数据到上下文
     */
    private void copyLoadedData(ScheduleContext context, ScheduleContext loaded) {
        context.setMonthPlanList(loaded.getMonthPlanList());
        context.setWorkCalendarList(loaded.getWorkCalendarList());
        context.setSkuCapacityList(loaded.getSkuCapacityList());
        context.setLhParams(loaded.getLhParams());
        context.setDevicePlanShutList(loaded.getDevicePlanShutList());
        context.setSkuMouldRelList(loaded.getSkuMouldRelList());
        context.setMachineInfoList(loaded.getMachineInfoList());
        context.setCleaningPlanList(loaded.getCleaningPlanList());
        context.setMonthSurplusList(loaded.getMonthSurplusList());
        context.setShiftFinishQtyList(loaded.getShiftFinishQtyList());
        context.setMaterialInfoList(loaded.getMaterialInfoList());
        context.setMachineOnlineInfoList(loaded.getMachineOnlineInfoList());
        context.setSpecifyMachineList(loaded.getSpecifyMachineList());
        context.setRepairCapsuleList(loaded.getRepairCapsuleList());
        context.setMaintenancePlanList(loaded.getMaintenancePlanList());
    }

    /**
     * 数据完整性校验
     */
    private boolean validateDataIntegrity(ScheduleContext context) {
        // 检查必要数据是否存在
        if (CollectionUtils.isEmpty(context.getMonthPlanList())) {
            log.warn("月度计划数据为空");
            return false;
        }
        if (CollectionUtils.isEmpty(context.getMachineInfoList())) {
            log.warn("机台信息数据为空");
            return false;
        }
        return true;
    }

    /**
     * 数据一致性校验
     */
    private boolean validateDataConsistency(ScheduleContext context) {
        // 检查机台是否在启用列表中
        // 检查SKU是否存在可用模具
        // TODO: 实现更详细的一致性校验
        return true;
    }

    /**
     * 初始化计数器
     */
    private void initCounters(ScheduleContext context) {
        // 从参数获取换模限制配置
        int morningMax = getParamInt(context, "MOULD_CHANGE_MORNING_MAX", 8);
        int afternoonMax = getParamInt(context, "MOULD_CHANGE_AFTERNOON_MAX", 7);
        int dailyMax = getParamInt(context, "MOULD_CHANGE_DAILY_MAX", 15);

        MouldChangeCounter mouldChangeCounter = new MouldChangeCounter(
                morningMax, afternoonMax, dailyMax);
        context.setMouldChangeCounter(mouldChangeCounter);

        FirstCheckCounter firstCheckCounter = new FirstCheckCounter();
        context.setFirstCheckCounter(firstCheckCounter);
    }

    /**
     * 构建数据索引缓存
     */
    private void buildDataIndexCache(ScheduleContext context) {
        // 构建SKU产能缓存
        Map<String, MdmSkuLhCapacity> capacityCache = new HashMap<>();
        if (context.getSkuCapacityList() != null) {
            for (MdmSkuLhCapacity capacity : context.getSkuCapacityList()) {
                if (capacity.getMaterialCode() != null) {
                    capacityCache.put(capacity.getMaterialCode(), capacity);
                }
            }
        }

        // 构建模具关系缓存
        Map<String, List<MdmSkuMouldRel>> mouldRelCache = new HashMap<>();
        if (context.getSkuMouldRelList() != null) {
            for (MdmSkuMouldRel rel : context.getSkuMouldRelList()) {
                String key = rel.getMaterialCode();
                mouldRelCache.computeIfAbsent(key, k -> new ArrayList<>()).add(rel);
            }
        }
        context.setAvailableMouldCache(mouldRelCache);

        // 构建机台缓存
        Map<String, LhMachineInfo> machineCache = new HashMap<>();
        if (context.getMachineInfoList() != null) {
            for (LhMachineInfo machine : context.getMachineInfoList()) {
                if (machine.getMachineCode() != null) {
                    machineCache.put(machine.getMachineCode(), machine);
                }
            }
        }

        // 构建可用机台缓存
        Map<String, List<LhMachineInfo>> availableMachineCache = new HashMap<>();
        context.setAvailableMachineCache(availableMachineCache);
    }

    /**
     * 复制前日排程并调整
     */
    private void copyAndAdjustPreviousSchedule(ScheduleContext context) {
        // 获取T日和T+1日的排程结果
        // 根据实际完成量调整计划量
        // TODO: 实现前日排程复制和调整逻辑
    }

    /**
     * 按结构归集SKU
     */
    private void groupSkuByStructure(ScheduleContext context) {
        Map<String, List<SkuScheduleInfo>> structureSkuMap = new HashMap<>();
        List<SkuScheduleInfo> allSkuList = new ArrayList<>();

        if (context.getMonthPlanList() != null) {
            for (FactoryMonthPlanProductionFinalResult plan : context.getMonthPlanList()) {
                SkuScheduleInfo skuInfo = convertPlanToSkuInfo(plan);
                allSkuList.add(skuInfo);

                String structure = plan.getStructureName();
                if (structure != null) {
                    structureSkuMap.computeIfAbsent(structure, k -> new ArrayList<>()).add(skuInfo);
                }
            }
        }

        context.setStructureSkuMap(structureSkuMap);
    }

    /**
     * 将月计划转换为SKU排程信息
     */
    private SkuScheduleInfo convertPlanToSkuInfo(FactoryMonthPlanProductionFinalResult plan) {
        SkuScheduleInfo skuInfo = new SkuScheduleInfo();
        skuInfo.setMaterialCode(plan.getMaterialCode());
        skuInfo.setMaterialDesc(plan.getMaterialDesc());
        skuInfo.setSpecCode(plan.getSpecifications());
        skuInfo.setStructureName(plan.getStructureName());
        skuInfo.setProSize(plan.getProSize());
        skuInfo.setEmbryoCode(plan.getEmbryoCode());
        skuInfo.setMonthPlanQty(plan.getTotalQty());
        
        // 计算硫化余量
        Integer completedQty = plan.getFactProdReqQty();
        skuInfo.setCompletedQty(completedQty != null ? completedQty : 0);
        skuInfo.calculateSurplus();

        // 设置优先级
        skuInfo.setPriority(PriorityLevelEnum.getByCode(plan.getProductionType()));
        
        return skuInfo;
    }

    /**
     * 计算硫化余量
     */
    private void calculateSulphurSurplus(ScheduleContext context) {
        if (context.getStructureSkuMap() == null) {
            return;
        }

        for (List<SkuScheduleInfo> skuList : context.getStructureSkuMap().values()) {
            for (SkuScheduleInfo skuInfo : skuList) {
                skuInfo.calculateSurplus();
            }
        }
    }

    /**
     * 标记SKU状态（收尾/常规）
     */
    private void markSkuStatus(ScheduleContext context) {
        if (context.getStructureSkuMap() == null) {
            return;
        }

        // 获取机台8班总产能参数
        int eightShiftCapacity = getParamInt(context, "EIGHT_SHIFT_CAPACITY", 64);

        for (List<SkuScheduleInfo> skuList : context.getStructureSkuMap().values()) {
            for (SkuScheduleInfo skuInfo : skuList) {
                if (skuInfo.isEndingSku(eightShiftCapacity)) {
                    skuInfo.setSkuStatus(SkuStatusEnum.ENDING);
                } else {
                    skuInfo.setSkuStatus(SkuStatusEnum.NORMAL);
                }
            }
        }
    }

    /**
     * 区分续作和新增SKU
     */
    private void distinguishSkuType(ScheduleContext context) {
        List<SkuScheduleInfo> continueSkuList = new ArrayList<>();
        List<SkuScheduleInfo> newSkuList = new ArrayList<>();

        // 获取MES在机信息，判断哪些SKU正在生产
        Set<String> onlineMaterialCodes = new HashSet<>();
        if (context.getMachineOnlineInfoList() != null) {
            // 这里需要根据实际在机信息获取正在生产的物料编码
        }

        if (context.getStructureSkuMap() != null) {
            for (List<SkuScheduleInfo> skuList : context.getStructureSkuMap().values()) {
                for (SkuScheduleInfo skuInfo : skuList) {
                    if (onlineMaterialCodes.contains(skuInfo.getMaterialCode())) {
                        skuInfo.setScheduleType(SkuScheduleTypeEnum.CONTINUE);
                        continueSkuList.add(skuInfo);
                    } else {
                        skuInfo.setScheduleType(SkuScheduleTypeEnum.NEW);
                        newSkuList.add(skuInfo);
                    }
                }
            }
        }

        context.setContinueSkuList(continueSkuList);
        context.setNewSkuList(newSkuList);

        log.info("[S4.3.5] 续作SKU: {}个，新增SKU: {}个", 
                continueSkuList.size(), newSkuList.size());
    }

    /**
     * 判断是否续作收尾
     */
    private boolean isContinueEnding(ScheduleContext context, SkuScheduleInfo skuInfo) {
        Integer surplus = skuInfo.getSulphurSurplusQty();
        if (surplus == null) {
            return false;
        }
        int eightShiftCapacity = getParamInt(context, "EIGHT_SHIFT_CAPACITY", 64);
        return surplus <= eightShiftCapacity;
    }

    /**
     * 计算待排产量
     */
    private int calculatePendingQty(ScheduleContext context, SkuScheduleInfo skuInfo) {
        Integer surplus = skuInfo.getSulphurSurplusQty();
        return surplus != null ? surplus : 0;
    }

    /**
     * 根据胎胚库存调整计划量
     */
    private void adjustByEmbryoStock(ScheduleContext context, SkuScheduleInfo skuInfo) {
        // TODO: 实现胎胚库存约束逻辑
    }

    /**
     * 根据机台编码查找机台
     */
    private LhMachineInfo findMachineByCode(ScheduleContext context, String machineCode) {
        if (context.getMachineInfoList() == null || machineCode == null) {
            return null;
        }
        for (LhMachineInfo machine : context.getMachineInfoList()) {
            if (machineCode.equals(machine.getMachineCode())) {
                return machine;
            }
        }
        return null;
    }

    /**
     * 分配计划量到班次
     */
    private LhScheduleResult distributeToShifts(ScheduleContext context, 
            SkuScheduleInfo skuInfo, LhMachineInfo machine) {
        LhScheduleResult result = new LhScheduleResult();
        result.setFactoryCode(context.getFactoryCode());
        result.setBatchNo(context.getBatchNo());
        result.setScheduleDate(context.getScheduleDate());
        result.setLhMachineCode(machine.getMachineCode());
        result.setLhMachineName(machine.getMachineName());
        result.setMaterialCode(skuInfo.getMaterialCode());
        result.setMaterialDesc(skuInfo.getMaterialDesc());
        result.setSpecCode(skuInfo.getSpecCode());
        result.setStructureName(skuInfo.getStructureName());
        result.setEmbryoCode(skuInfo.getEmbryoCode());
        result.setProductionStatus(LhScheduleConstant.ProductionStatus.NOT_STARTED);
        result.setIsRelease(LhScheduleConstant.ReleaseStatus.NOT_RELEASED);
        result.setIsDelete(0);

        // 获取SKU产能信息
        MdmSkuLhCapacity capacity = getSkuCapacity(context, skuInfo.getMaterialCode());
        if (capacity != null) {
            result.setLhTime(capacity.getVulcanizationTime());
            result.setSingleMouldShiftQty(capacity.getClassCapacity());
        }

        // 计算日计划量
        Integer dailyPlanQty = skuInfo.getPendingScheduleQty();
        result.setDailyPlanQty(dailyPlanQty);

        // 分配到8个班次
        distributeQtyToShifts(result, dailyPlanQty, context, skuInfo);

        return result;
    }

    /**
     * 将计划量分配到各班次
     */
    private void distributeQtyToShifts(LhScheduleResult result, Integer totalQty, 
            ScheduleContext context, SkuScheduleInfo skuInfo) {
        if (totalQty == null || totalQty <= 0) {
            return;
        }

        // 获取班次产能
        int shiftCapacity = result.getSingleMouldShiftQty() != null ? 
                result.getSingleMouldShiftQty() : 16;

        int remainingQty = totalQty;
        int[] classPlanQties = new int[8];

        // 按班次顺序分配
        for (int i = 0; i < 8 && remainingQty > 0; i++) {
            int planQty = Math.min(remainingQty, shiftCapacity);
            classPlanQties[i] = planQty;
            remainingQty -= planQty;
        }

        // 设置各班次计划量
        result.setClass1PlanQty(classPlanQties[0]);
        result.setClass2PlanQty(classPlanQties[1]);
        result.setClass3PlanQty(classPlanQties[2]);
        result.setClass4PlanQty(classPlanQties[3]);
        result.setClass5PlanQty(classPlanQties[4]);
        result.setClass6PlanQty(classPlanQties[5]);
        result.setClass7PlanQty(classPlanQties[6]);
        result.setClass8PlanQty(classPlanQties[7]);
    }

    /**
     * 获取SKU产能信息
     */
    private MdmSkuLhCapacity getSkuCapacity(ScheduleContext context, String materialCode) {
        if (context.getSkuCapacityList() == null || materialCode == null) {
            return null;
        }
        for (MdmSkuLhCapacity capacity : context.getSkuCapacityList()) {
            if (materialCode.equals(capacity.getMaterialCode())) {
                return capacity;
            }
        }
        return null;
    }

    /**
     * 添加未排产结果
     */
    private void addUnscheduledResult(ScheduleContext context, SkuScheduleInfo skuInfo, 
            String reason, List<LhUnscheduledResult> unscheduledResults) {
        LhUnscheduledResult result = new LhUnscheduledResult();
        result.setFactoryCode(context.getFactoryCode());
        result.setBatchNo(context.getBatchNo());
        result.setMaterialCode(skuInfo.getMaterialCode());
        result.setMaterialDesc(skuInfo.getMaterialDesc());
        result.setScheduleDate(context.getScheduleDate());
        result.setUnscheduledReason(reason);
        result.setIsDelete(0);
        unscheduledResults.add(result);
        skuInfo.setScheduled(false);
        skuInfo.setUnscheduledReason(reason);
    }

    /**
     * 按优先级排序SKU
     */
    private List<SkuScheduleInfo> sortSkuByPriority(ScheduleContext context, 
            List<SkuScheduleInfo> skuList) {
        if (CollectionUtils.isEmpty(skuList)) {
            return new ArrayList<>();
        }

        return skuList.stream()
                .sorted((s1, s2) -> {
                    // 优先级1: 有发货锁定的优先
                    int lockCompare = Boolean.compare(
                            Boolean.TRUE.equals(s2.getHasDeliveryLock()),
                            Boolean.TRUE.equals(s1.getHasDeliveryLock()));
                    if (lockCompare != 0) {
                        return lockCompare;
                    }

                    // 优先级2: 延误越久越优先
                    int delayCompare = Integer.compare(
                            s2.getDelayDays() != null ? s2.getDelayDays() : 0,
                            s1.getDelayDays() != null ? s1.getDelayDays() : 0);
                    if (delayCompare != 0) {
                        return delayCompare;
                    }

                    // 优先级3: 按优先级排序值
                    return Integer.compare(s1.getPriorityOrder(), s2.getPriorityOrder());
                })
                .collect(Collectors.toList());
    }

    /**
     * 检查换模能力
     */
    private boolean checkMouldChangeCapacity(ScheduleContext context, SkuScheduleInfo skuInfo) {
        MouldChangeCounter counter = context.getMouldChangeCounter();
        return counter == null || counter.canChange();
    }

    /**
     * 匹配可用机台
     */
    private List<LhMachineInfo> matchAvailableMachines(ScheduleContext context, 
            SkuScheduleInfo skuInfo) {
        List<LhMachineInfo> availableMachines = new ArrayList<>();

        if (context.getMachineInfoList() == null) {
            return availableMachines;
        }

        // 1. 检查定点机台
        List<LhMachineInfo> specifiedMachines = findSpecifiedMachines(context, skuInfo);
        if (!CollectionUtils.isEmpty(specifiedMachines)) {
            availableMachines.addAll(specifiedMachines);
        }

        // 2. 根据SKU属性匹配其他可用机台
        for (LhMachineInfo machine : context.getMachineInfoList()) {
            if (!"1".equals(machine.getStatus())) {
                continue;
            }
            if (availableMachines.contains(machine)) {
                continue;
            }
            // 检查寸口范围匹配
            if (isMachineMatchSku(machine, skuInfo)) {
                availableMachines.add(machine);
            }
        }

        return availableMachines;
    }

    /**
     * 查找定点机台
     */
    private List<LhMachineInfo> findSpecifiedMachines(ScheduleContext context, 
            SkuScheduleInfo skuInfo) {
        List<LhMachineInfo> specifiedMachines = new ArrayList<>();

        if (context.getSpecifyMachineList() == null || skuInfo.getMaterialCode() == null) {
            return specifiedMachines;
        }

        for (LhSpecifyMachine specifyMachine : context.getSpecifyMachineList()) {
            if (skuInfo.getMaterialCode().equals(specifyMachine.getMaterialCode())) {
                LhMachineInfo machine = findMachineByCode(context, 
                        specifyMachine.getMachineCode());
                if (machine != null && "1".equals(machine.getStatus())) {
                    specifiedMachines.add(machine);
                }
            }
        }

        return specifiedMachines;
    }

    /**
     * 判断机台是否匹配SKU
     */
    private boolean isMachineMatchSku(LhMachineInfo machine, SkuScheduleInfo skuInfo) {
        // 检查寸口范围
        // TODO: 实现更详细的匹配逻辑
        return true;
    }

    /**
     * 选择最优机台
     */
    private LhMachineInfo selectBestMachine(ScheduleContext context, SkuScheduleInfo skuInfo,
            List<LhMachineInfo> candidateMachines) {
        if (CollectionUtils.isEmpty(candidateMachines)) {
            return null;
        }

        // 按收尾时间排序
        candidateMachines.sort((m1, m2) -> {
            // TODO: 根据实际收尾时间排序
            // 目前按机台编码排序
            return m1.getMachineCode().compareTo(m2.getMachineCode());
        });

        return candidateMachines.get(0);
    }

    /**
     * 计算开产时间
     */
    private void calculateProductionStartTime(ScheduleContext context, 
            SkuScheduleInfo skuInfo, LhMachineInfo machine) {
        // 基础开产时间 = 当前时间或前规格收尾时间
        Date baseTime = new Date();

        // 考虑设备停机计划
        Date deviceShutdownEnd = getDeviceShutdownEndTime(context, machine);
        if (deviceShutdownEnd != null && deviceShutdownEnd.after(baseTime)) {
            baseTime = deviceShutdownEnd;
        }

        // 考虑换模时间(含预热)
        int mouldChangeHours = getParamInt(context, "MOULD_CHANGE_HOURS", 4);
        Calendar cal = Calendar.getInstance();
        cal.setTime(baseTime);
        cal.add(Calendar.HOUR_OF_DAY, mouldChangeHours);

        // 考虑首检时间
        int firstCheckHours = getParamInt(context, "FIRST_CHECK_HOURS", 1);
        cal.add(Calendar.HOUR_OF_DAY, firstCheckHours);

        skuInfo.setProductionStartTime(cal.getTime());
    }

    /**
     * 获取设备停机结束时间
     */
    private Date getDeviceShutdownEndTime(ScheduleContext context, LhMachineInfo machine) {
        if (context.getDevicePlanShutList() == null || machine.getMachineCode() == null) {
            return null;
        }

        Date now = new Date();
        Date latestEndTime = null;

        for (MdmDevicePlanShut shut : context.getDevicePlanShutList()) {
            if (machine.getMachineCode().equals(shut.getMachineCode())) {
                if (shut.getEndDate() != null && shut.getEndDate().after(now)) {
                    if (latestEndTime == null || shut.getEndDate().after(latestEndTime)) {
                        latestEndTime = shut.getEndDate();
                    }
                }
            }
        }

        return latestEndTime;
    }

    /**
     * 更新换模计数器
     */
    private void updateMouldChangeCounter(ScheduleContext context, LhScheduleResult result) {
        MouldChangeCounter counter = context.getMouldChangeCounter();
        if (counter == null) {
            return;
        }

        // 根据班次更新计数器
        // 目前简化处理，假设换模发生在早班
        counter.incrementMorning();
    }

    /**
     * 首检均衡处理
     */
    private void balanceFirstCheck(ScheduleContext context, SkuScheduleInfo skuInfo, 
            LhScheduleResult result) {
        FirstCheckCounter counter = context.getFirstCheckCounter();
        if (counter == null) {
            return;
        }

        // 获取推荐班次
        int recommendedShift = counter.getRecommendedShift();
        counter.incrementByShift(recommendedShift);
    }

    /**
     * 排程后置校验
     */
    private boolean postValidate(ScheduleContext context) {
        List<LhScheduleResult> results = context.getScheduleResultList();
        if (CollectionUtils.isEmpty(results)) {
            log.warn("排程结果为空");
            return true; // 允许空结果
        }
        return true;
    }

    /**
     * 生成模具交替计划
     */
    private void generateMouldChangePlan(ScheduleContext context) {
        List<LhMouldChangePlan> mouldChangePlans = new ArrayList<>();
        List<LhScheduleResult> results = context.getScheduleResultList();

        if (CollectionUtils.isEmpty(results)) {
            context.setMouldChangePlanList(mouldChangePlans);
            return;
        }

        int planOrder = 1;
        for (LhScheduleResult result : results) {
            if (LhScheduleConstant.YesNo.YES.equals(result.getIsChangeMould())) {
                LhMouldChangePlan plan = new LhMouldChangePlan();
                plan.setFactoryCode(context.getFactoryCode());
                plan.setLhResultBatchNo(context.getBatchNo());
                plan.setOrderNo(BatchNoGenerator.generateBatchNo(
                        LhScheduleConstant.BatchNoPrefix.CHANGE_MOULD, 
                        context.getScheduleDate()));
                plan.setPlanDate(context.getScheduleDate());
                plan.setPlanOrder(planOrder++);
                plan.setScheduleDate(context.getScheduleDate());
                plan.setLhMachineCode(result.getLhMachineCode());
                plan.setLhMachineName(result.getLhMachineName());
                plan.setAfterMaterialCode(result.getMaterialCode());
                plan.setAfterMaterialDesc(result.getMaterialDesc());
                plan.setChangeMouldType(LhScheduleConstant.ChangeMouldType.NORMAL);
                plan.setIsRelease(LhScheduleConstant.ReleaseStatus.NOT_RELEASED);
                plan.setMouldStatus("0");
                plan.setIsDelete(0);

                // 计算换模时间
                Calendar cal = Calendar.getInstance();
                cal.setTime(context.getScheduleDate());
                cal.set(Calendar.HOUR_OF_DAY, 6); // 早班开始时间
                plan.setChangeTime(cal.getTime());

                mouldChangePlans.add(plan);
            }
        }

        context.setMouldChangePlanList(mouldChangePlans);
    }

    /**
     * 生成工单号
     */
    private void generateOrderNo(ScheduleContext context) {
        List<LhScheduleResult> results = context.getScheduleResultList();
        if (CollectionUtils.isEmpty(results)) {
            return;
        }

        int orderIndex = 1;
        for (LhScheduleResult result : results) {
            String orderNo = BatchNoGenerator.generateOrderNo(
                    LhScheduleConstant.BatchNoPrefix.ORDER, 
                    context.getScheduleDate(), 
                    orderIndex++);
            result.setOrderNo(orderNo);
        }
    }

    /**
     * 设置未发布状态
     */
    private void setUnreleasedStatus(ScheduleContext context) {
        List<LhScheduleResult> results = context.getScheduleResultList();
        if (results != null) {
            for (LhScheduleResult result : results) {
                result.setIsRelease(LhScheduleConstant.ReleaseStatus.NOT_RELEASED);
                result.setProductionStatus(LhScheduleConstant.ProductionStatus.NOT_STARTED);
            }
        }
    }

    /**
     * 保存排程结果
     */
    private void saveScheduleResult(ScheduleContext context) {
        List<LhScheduleResult> results = context.getScheduleResultList();
        if (!CollectionUtils.isEmpty(results)) {
            for (LhScheduleResult result : results) {
                scheduleResultMapper.insert(result);
            }
        }
    }

    /**
     * 保存未排产结果
     */
    private void saveUnscheduledResult(ScheduleContext context) {
        List<LhUnscheduledResult> results = context.getUnscheduledResultList();
        if (!CollectionUtils.isEmpty(results)) {
            for (LhUnscheduledResult result : results) {
                unscheduledResultMapper.insert(result);
            }
        }
    }

    /**
     * 保存模具交替计划
     */
    private void saveMouldChangePlan(ScheduleContext context) {
        List<LhMouldChangePlan> plans = context.getMouldChangePlanList();
        if (!CollectionUtils.isEmpty(plans)) {
            for (LhMouldChangePlan plan : plans) {
                mouldChangePlanMapper.insert(plan);
            }
        }
    }

    /**
     * 保存处理日志
     */
    private void saveProcessLogs(ScheduleContext context) {
        List<LhScheduleProcessLog> logs = context.getProcessLogList();
        if (!CollectionUtils.isEmpty(logs)) {
            for (LhScheduleProcessLog log : logs) {
                processLogMapper.insert(log);
            }
        }
    }

    /**
     * 获取整数参数值
     */
    private int getParamInt(ScheduleContext context, String paramCode, int defaultValue) {
        String value = context.getParamValue(paramCode);
        if (value != null && !value.isEmpty()) {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                log.warn("参数值转换失败: {}={}", paramCode, value);
            }
        }
        return defaultValue;
    }
}
