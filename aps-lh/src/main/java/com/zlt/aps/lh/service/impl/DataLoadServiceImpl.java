package com.zlt.aps.lh.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zlt.aps.lh.api.domain.entity.*;
import com.zlt.aps.lh.api.domain.model.MachineCapacity;
import com.zlt.aps.lh.api.domain.model.MouldInfo;
import com.zlt.aps.lh.api.domain.model.PlanTask;
import com.zlt.aps.lh.api.dto.ScheduleRequestDTO;
import com.zlt.aps.lh.mapper.*;
import com.zlt.aps.lh.service.DataLoadService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 数据加载服务实现类
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
@Service
public class DataLoadServiceImpl implements DataLoadService {

    @Autowired
    private LhMonthPlanMapper lhMonthPlanMapper;

    @Autowired
    private LhMachineInfoMapper lhMachineInfoMapper;

    @Autowired
    private LhMachineStatusMapper lhMachineStatusMapper;

    @Autowired
    private LhMachineSkuRelMapper lhMachineSkuRelMapper;

    @Autowired
    private SkuMouldRelMapper skuMouldRelMapper;

    @Autowired
    private LhShiftPlanMapper lhShiftPlanMapper;

    @Autowired
    private ProSkuMapper proSkuMapper;

    @Autowired
    private ProMouldMapper proMouldMapper;

    /**
     * 加载月度生产计划
     *
     * @param request 排程请求
     * @return 月度计划列表
     */
    @Override
    public List<PlanTask> loadMonthPlan(ScheduleRequestDTO request) {
        log.info("加载月度生产计划，计划月份：{}, 分厂编号：{}", request.getPlanMonth(), request.getFactoryCode());
        
        List<PlanTask> planTasks = new ArrayList<>();
        try {
            LambdaQueryWrapper<LhMonthPlan> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(LhMonthPlan::getPlanMonth, request.getPlanMonth())
                    .eq(LhMonthPlan::getFactoryCode, request.getFactoryCode())
                    .in(LhMonthPlan::getPlanStatus, "0", "1")
                    .orderByAsc(LhMonthPlan::getPriority)
                    .orderByAsc(LhMonthPlan::getDemandDate);
            
            List<LhMonthPlan> monthPlanList = lhMonthPlanMapper.selectList(queryWrapper);
            
            if (!CollectionUtils.isEmpty(monthPlanList)) {
                for (LhMonthPlan monthPlan : monthPlanList) {
                    PlanTask planTask = convertToPlanTask(monthPlan);
                    planTasks.add(planTask);
                }
            }
            log.info("加载月度生产计划完成，共{}条", planTasks.size());
        } catch (Exception e) {
            log.error("加载月度生产计划失败", e);
        }
        return planTasks;
    }

    /**
     * 加载机台产能信息
     *
     * @param request 排程请求
     * @return 机台产能列表
     */
    @Override
    public List<MachineCapacity> loadMachineCapacity(ScheduleRequestDTO request) {
        log.info("加载机台产能信息，分厂编号：{}", request.getFactoryCode());
        
        List<MachineCapacity> machineCapacities = new ArrayList<>();
        try {
            // 加载机台基本信息
            LambdaQueryWrapper<LhMachineInfo> machineQuery = new LambdaQueryWrapper<>();
            machineQuery.eq(LhMachineInfo::getFactoryCode, request.getFactoryCode())
                    .eq(LhMachineInfo::getMachineStatus, "1");
            
            List<LhMachineInfo> machineInfoList = lhMachineInfoMapper.selectList(machineQuery);
            
            // 加载机台SKU关系
            Map<String, List<LhMachineSkuRel>> machineSkuRelMap = loadMachineSkuRelMap(request.getFactoryCode());
            
            // 加载机台状态
            Map<String, LhMachineStatus> machineStatusMap = loadMachineStatusMap(request.getScheduleDate(), request.getShift());
            
            for (LhMachineInfo machineInfo : machineInfoList) {
                MachineCapacity capacity = convertToMachineCapacity(machineInfo);
                
                // 设置首检机台标识
                List<LhMachineSkuRel> skuRels = machineSkuRelMap.get(machineInfo.getLhMachineCode());
                if (!CollectionUtils.isEmpty(skuRels)) {
                    capacity.setIsFirstCheck(skuRels.stream().anyMatch(r -> "1".equals(r.getIsFirstCheck())));
                }
                
                // 设置当前状态
                LhMachineStatus status = machineStatusMap.get(machineInfo.getLhMachineCode());
                if (status != null) {
                    capacity.setCurrentMaterialCode(status.getCurrentMaterialCode());
                    capacity.setCurrentMouldCode(status.getCurrentMouldCode());
                    capacity.setCurrentBatchNo(status.getCurrentBatchNo());
                    capacity.setMachineStatus(status.getMachineStatus());
                    capacity.setPlanStartTime(status.getPlanStartTime());
                    capacity.setPlanEndTime(status.getPlanEndTime());
                }
                
                machineCapacities.add(capacity);
            }
            log.info("加载机台产能信息完成，共{}条", machineCapacities.size());
        } catch (Exception e) {
            log.error("加载机台产能信息失败", e);
        }
        return machineCapacities;
    }

    /**
     * 加载模具信息
     *
     * @param request 排程请求
     * @return 模具信息列表
     */
    @Override
    public List<MouldInfo> loadMouldInfo(ScheduleRequestDTO request) {
        log.info("加载模具信息");
        
        List<MouldInfo> mouldInfoList = new ArrayList<>();
        try {
            // 加载SKU模具关系
            List<SkuMouldRel> skuMouldRelList = skuMouldRelMapper.selectList(new LambdaQueryWrapper<>());
            
            // 加载模具主数据
            Map<String, ProMould> mouldMap = loadMouldMap();
            
            for (SkuMouldRel rel : skuMouldRelList) {
                MouldInfo mouldInfo = new MouldInfo();
                mouldInfo.setMouldCode(rel.getMouldCode());
                mouldInfo.setMouldName(rel.getMouldName());
                mouldInfo.setMaterialCode(rel.getMaterialCode());
                mouldInfo.setIsShared("1".equals(rel.getIsShared()));
                mouldInfo.setSpecifiedMachineCode(rel.getSpecifiedMachineCode());
                
                ProMould mould = mouldMap.get(rel.getMouldCode());
                if (mould != null) {
                    mouldInfo.setMouldType(mould.getMouldType());
                    mouldInfo.setMouldSpec(mould.getMouldSpec());
                    mouldInfo.setProSize(mould.getProSize());
                    mouldInfo.setCurrentStatus(mould.getCurrentStatus());
                    mouldInfo.setCurrentMachineCode(mould.getCurrentMachineCode());
                    mouldInfo.setTotalUsageCount(mould.getTotalUsageCount());
                    mouldInfo.setMaxUsageCount(mould.getMaxUsageCount());
                }
                
                mouldInfoList.add(mouldInfo);
            }
            log.info("加载模具信息完成，共{}条", mouldInfoList.size());
        } catch (Exception e) {
            log.error("加载模具信息失败", e);
        }
        return mouldInfoList;
    }

    /**
     * 加载班次计划
     *
     * @param request 排程请求
     * @return 班次计划
     */
    @Override
    public LhShiftPlan loadShiftPlan(ScheduleRequestDTO request) {
        log.info("加载班次计划，日期：{}, 班次：{}", request.getScheduleDate(), request.getShift());
        
        try {
            LambdaQueryWrapper<LhShiftPlan> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(LhShiftPlan::getPlanDate, request.getScheduleDate())
                    .eq(LhShiftPlan::getFactoryCode, request.getFactoryCode())
                    .eq(LhShiftPlan::getShift, request.getShift());
            
            return lhShiftPlanMapper.selectOne(queryWrapper);
        } catch (Exception e) {
            log.error("加载班次计划失败", e);
            return null;
        }
    }

    /**
     * 加载SKU主数据
     *
     * @return SKU主数据Map
     */
    @Override
    public Map<String, ProSku> loadSkuMaster() {
        log.info("加载SKU主数据");
        
        try {
            List<ProSku> skuList = proSkuMapper.selectList(new LambdaQueryWrapper<>());
            return skuList.stream().collect(Collectors.toMap(ProSku::getMaterialCode, s -> s, (k1, k2) -> k1));
        } catch (Exception e) {
            log.error("加载SKU主数据失败", e);
            return Collections.emptyMap();
        }
    }

    /**
     * 转换为PlanTask
     */
    private PlanTask convertToPlanTask(LhMonthPlan monthPlan) {
        PlanTask planTask = new PlanTask();
        planTask.setMonthPlanId(monthPlan.getId());
        planTask.setMaterialCode(monthPlan.getMaterialCode());
        planTask.setMaterialName(monthPlan.getMaterialName());
        planTask.setSpecModel(monthPlan.getSpecModel());
        planTask.setPlanQty(monthPlan.getPlanQty());
        planTask.setScheduledQty(monthPlan.getScheduledQty());
        planTask.setPendingQty(monthPlan.getUnscheduledQty());
        planTask.setPriority(monthPlan.getPriority());
        planTask.setDemandDate(monthPlan.getDemandDate());
        planTask.setPlanSource(monthPlan.getPlanSource());
        planTask.setFactoryCode(monthPlan.getFactoryCode());
        planTask.setPlanMonth(monthPlan.getPlanMonth());
        return planTask;
    }

    /**
     * 转换为MachineCapacity
     */
    private MachineCapacity convertToMachineCapacity(LhMachineInfo machineInfo) {
        MachineCapacity capacity = new MachineCapacity();
        capacity.setLhMachineCode(machineInfo.getLhMachineCode());
        capacity.setLhMachineName(machineInfo.getLhMachineName());
        capacity.setMachineType(machineInfo.getMachineType());
        capacity.setProSize(machineInfo.getProSize());
        capacity.setMouldQty(machineInfo.getMouldQty());
        return capacity;
    }

    /**
     * 加载机台SKU关系Map
     */
    private Map<String, List<LhMachineSkuRel>> loadMachineSkuRelMap(String factoryCode) {
        List<LhMachineSkuRel> list = lhMachineSkuRelMapper.selectList(new LambdaQueryWrapper<>());
        return list.stream().collect(Collectors.groupingBy(LhMachineSkuRel::getLhMachineCode));
    }

    /**
     * 加载机台状态Map
     */
    private Map<String, LhMachineStatus> loadMachineStatusMap(java.util.Date scheduleDate, String shift) {
        LambdaQueryWrapper<LhMachineStatus> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(LhMachineStatus::getStatusDate, scheduleDate)
                .eq(LhMachineStatus::getShift, shift);
        
        List<LhMachineStatus> list = lhMachineStatusMapper.selectList(queryWrapper);
        return list.stream().collect(Collectors.toMap(LhMachineStatus::getLhMachineCode, s -> s, (k1, k2) -> k1));
    }

    /**
     * 加载模具Map
     */
    private Map<String, ProMould> loadMouldMap() {
        List<ProMould> list = proMouldMapper.selectList(new LambdaQueryWrapper<>());
        return list.stream().collect(Collectors.toMap(ProMould::getMouldCode, m -> m, (k1, k2) -> k1));
    }
}
