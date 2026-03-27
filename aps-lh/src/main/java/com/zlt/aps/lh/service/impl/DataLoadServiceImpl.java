package com.zlt.aps.lh.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zlt.aps.lh.api.domain.entity.*;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.ScheduleRequestDTO;
import com.zlt.aps.lh.mapper.*;
import com.zlt.aps.lh.service.DataLoadService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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
    private FactoryMonthPlanProductionFinalResultMapper monthPlanMapper;

    @Autowired
    private LhMachineInfoMapper lhMachineInfoMapper;

    @Autowired
    private MdmSkuMouldRelMapper mdmSkuMouldRelMapper;

    @Autowired
    private MdmWorkCalendarMapper mdmWorkCalendarMapper;

    @Autowired
    private MdmSkuLhCapacityMapper mdmSkuLhCapacityMapper;

    @Autowired
    private LhParamsMapper lhParamsMapper;

    @Autowired
    private MdmDevicePlanShutMapper mdmDevicePlanShutMapper;

    @Autowired
    private LhCleaningPlanMapper lhCleaningPlanMapper;

    @Autowired
    private MdmMonthSurplusMapper mdmMonthSurplusMapper;

    @Autowired
    private LhShiftFinishQtyMapper lhShiftFinishQtyMapper;

    @Autowired
    private MdmMaterialInfoMapper mdmMaterialInfoMapper;

    @Autowired
    private MdmLhMachineOnlineInfoMapper mdmLhMachineOnlineInfoMapper;

    @Autowired
    private LhSpecifyMachineMapper lhSpecifyMachineMapper;

    @Autowired
    private MdmLhRepairCapsuleMapper mdmLhRepairCapsuleMapper;

    @Autowired
    private MdmDevMaintenancePlanMapper mdmDevMaintenancePlanMapper;

    /**
     * 加载排程所需的所有数据
     *
     * @param request 排程请求
     * @return 排程上下文
     */
    @Override
    public ScheduleContext loadScheduleData(ScheduleRequestDTO request) {
        log.info("开始加载排程数据，批次号：{}，分厂：{}", request.getBatchNo(), request.getFactoryCode());
        
        ScheduleContext context = new ScheduleContext();
        context.setBatchNo(request.getBatchNo());
        context.setScheduleDate(request.getScheduleDate());
        context.setFactoryCode(request.getFactoryCode());
        context.setMonthPlanVersion(request.getMonthPlanVersion());
        context.setProductionVersion(request.getProductionVersion());
        
        // 加载各类数据
        loadMonthPlan(context, request);
        loadMachineCapacity(context, request);
        loadMouldInfo(context, request);
        loadWorkCalendar(context, request);
        loadSkuCapacity(context, request);
        loadParams(context, request);
        loadDevicePlanShut(context, request);
        loadCleaningPlan(context, request);
        loadMonthSurplus(context, request);
        loadShiftFinishQty(context, request);
        loadMaterialInfo(context, request);
        loadMachineOnlineInfo(context, request);
        loadSpecifyMachine(context, request);
        loadRepairCapsule(context, request);
        loadMaintenancePlan(context, request);
        
        log.info("排程数据加载完成");
        return context;
    }

    /**
     * 加载月度生产计划
     */
    @Override
    public ScheduleContext loadMonthPlan(ScheduleRequestDTO request) {
        ScheduleContext context = new ScheduleContext();
        loadMonthPlan(context, request);
        return context;
    }

    /**
     * 加载月度生产计划
     */
    private void loadMonthPlan(ScheduleContext context, ScheduleRequestDTO request) {
        try {
            LambdaQueryWrapper<FactoryMonthPlanProductionFinalResult> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(FactoryMonthPlanProductionFinalResult::getFactoryCode, request.getFactoryCode());
            
            if (request.getMonthPlanVersion() != null) {
                queryWrapper.eq(FactoryMonthPlanProductionFinalResult::getMonthPlanVersion, request.getMonthPlanVersion());
            }
            
            List<FactoryMonthPlanProductionFinalResult> monthPlanList = monthPlanMapper.selectList(queryWrapper);
            context.setMonthPlanList(monthPlanList != null ? monthPlanList : new ArrayList<>());
            log.info("加载月度生产计划完成，共{}条", context.getMonthPlanList().size());
        } catch (Exception e) {
            log.error("加载月度生产计划失败", e);
            context.setMonthPlanList(new ArrayList<>());
        }
    }

    /**
     * 加载机台产能信息
     */
    @Override
    public void loadMachineCapacity(ScheduleContext context, ScheduleRequestDTO request) {
        try {
            LambdaQueryWrapper<LhMachineInfo> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(LhMachineInfo::getFactoryCode, request.getFactoryCode());
            queryWrapper.eq(LhMachineInfo::getStatus, "1");
            
            List<LhMachineInfo> machineInfoList = lhMachineInfoMapper.selectList(queryWrapper);
            context.setMachineInfoList(machineInfoList != null ? machineInfoList : new ArrayList<>());
            log.info("加载机台产能信息完成，共{}条", context.getMachineInfoList().size());
        } catch (Exception e) {
            log.error("加载机台产能信息失败", e);
            context.setMachineInfoList(new ArrayList<>());
        }
    }

    /**
     * 加载模具信息
     */
    @Override
    public void loadMouldInfo(ScheduleContext context, ScheduleRequestDTO request) {
        try {
            LambdaQueryWrapper<MdmSkuMouldRel> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(MdmSkuMouldRel::getFactoryCode, request.getFactoryCode());
            
            List<MdmSkuMouldRel> skuMouldRelList = mdmSkuMouldRelMapper.selectList(queryWrapper);
            context.setSkuMouldRelList(skuMouldRelList != null ? skuMouldRelList : new ArrayList<>());
            log.info("加载SKU模具关系完成，共{}条", context.getSkuMouldRelList().size());
        } catch (Exception e) {
            log.error("加载模具信息失败", e);
            context.setSkuMouldRelList(new ArrayList<>());
        }
    }

    /**
     * 加载工作日历
     */
    private void loadWorkCalendar(ScheduleContext context, ScheduleRequestDTO request) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
            String yearMonth = sdf.format(request.getScheduleDate());
            
            LambdaQueryWrapper<MdmWorkCalendar> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(MdmWorkCalendar::getFactoryCode, request.getFactoryCode());
            queryWrapper.likeRight(MdmWorkCalendar::getProductionDate, yearMonth.substring(0, 7));
            
            List<MdmWorkCalendar> workCalendarList = mdmWorkCalendarMapper.selectList(queryWrapper);
            context.setWorkCalendarList(workCalendarList != null ? workCalendarList : new ArrayList<>());
            log.info("加载工作日历完成，共{}条", context.getWorkCalendarList().size());
        } catch (Exception e) {
            log.error("加载工作日历失败", e);
            context.setWorkCalendarList(new ArrayList<>());
        }
    }

    /**
     * 加载SKU产能
     */
    private void loadSkuCapacity(ScheduleContext context, ScheduleRequestDTO request) {
        try {
            LambdaQueryWrapper<MdmSkuLhCapacity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(MdmSkuLhCapacity::getFactoryCode, request.getFactoryCode());
            
            List<MdmSkuLhCapacity> skuCapacityList = mdmSkuLhCapacityMapper.selectList(queryWrapper);
            context.setSkuCapacityList(skuCapacityList != null ? skuCapacityList : new ArrayList<>());
            log.info("加载SKU产能完成，共{}条", context.getSkuCapacityList().size());
        } catch (Exception e) {
            log.error("加载SKU产能失败", e);
            context.setSkuCapacityList(new ArrayList<>());
        }
    }

    /**
     * 加载硫化参数
     */
    private void loadParams(ScheduleContext context, ScheduleRequestDTO request) {
        try {
            LambdaQueryWrapper<LhParams> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(LhParams::getFactoryCode, request.getFactoryCode());
            
            List<LhParams> paramsList = lhParamsMapper.selectList(queryWrapper);
            if (!CollectionUtils.isEmpty(paramsList)) {
                context.setLhParams(paramsList.get(0));
            }
            log.info("加载硫化参数完成");
        } catch (Exception e) {
            log.error("加载硫化参数失败", e);
        }
    }

    /**
     * 加载设备计划停机
     */
    private void loadDevicePlanShut(ScheduleContext context, ScheduleRequestDTO request) {
        try {
            LambdaQueryWrapper<MdmDevicePlanShut> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(MdmDevicePlanShut::getFactoryCode, request.getFactoryCode());
            queryWrapper.eq(MdmDevicePlanShut::getMachineType, "硫化");
            
            List<MdmDevicePlanShut> devicePlanShutList = mdmDevicePlanShutMapper.selectList(queryWrapper);
            context.setDevicePlanShutList(devicePlanShutList != null ? devicePlanShutList : new ArrayList<>());
            log.info("加载设备计划停机完成，共{}条", context.getDevicePlanShutList().size());
        } catch (Exception e) {
            log.error("加载设备计划停机失败", e);
            context.setDevicePlanShutList(new ArrayList<>());
        }
    }

    /**
     * 加载模具清洗计划
     */
    private void loadCleaningPlan(ScheduleContext context, ScheduleRequestDTO request) {
        try {
            LambdaQueryWrapper<LhCleaningPlan> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(LhCleaningPlan::getPlanStatus, "待清洗");
            
            List<LhCleaningPlan> cleaningPlanList = lhCleaningPlanMapper.selectList(queryWrapper);
            context.setCleaningPlanList(cleaningPlanList != null ? cleaningPlanList : new ArrayList<>());
            log.info("加载模具清洗计划完成，共{}条", context.getCleaningPlanList().size());
        } catch (Exception e) {
            log.error("加载模具清洗计划失败", e);
            context.setCleaningPlanList(new ArrayList<>());
        }
    }

    /**
     * 加载月底计划余量
     */
    private void loadMonthSurplus(ScheduleContext context, ScheduleRequestDTO request) {
        try {
            LambdaQueryWrapper<MdmMonthSurplus> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(MdmMonthSurplus::getFactoryCode, request.getFactoryCode());
            
            List<MdmMonthSurplus> monthSurplusList = mdmMonthSurplusMapper.selectList(queryWrapper);
            context.setMonthSurplusList(monthSurplusList != null ? monthSurplusList : new ArrayList<>());
            log.info("加载月底计划余量完成，共{}条", context.getMonthSurplusList().size());
        } catch (Exception e) {
            log.error("加载月底计划余量失败", e);
            context.setMonthSurplusList(new ArrayList<>());
        }
    }

    /**
     * 加载班次完成量
     */
    private void loadShiftFinishQty(ScheduleContext context, ScheduleRequestDTO request) {
        try {
            LambdaQueryWrapper<LhShiftFinishQty> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(LhShiftFinishQty::getScheduleDate, request.getScheduleDate());
            queryWrapper.eq(LhShiftFinishQty::getIsDelete, 0);
            
            List<LhShiftFinishQty> shiftFinishQtyList = lhShiftFinishQtyMapper.selectList(queryWrapper);
            context.setShiftFinishQtyList(shiftFinishQtyList != null ? shiftFinishQtyList : new ArrayList<>());
            log.info("加载班次完成量完成，共{}条", context.getShiftFinishQtyList().size());
        } catch (Exception e) {
            log.error("加载班次完成量失败", e);
            context.setShiftFinishQtyList(new ArrayList<>());
        }
    }

    /**
     * 加载物料信息
     */
    private void loadMaterialInfo(ScheduleContext context, ScheduleRequestDTO request) {
        try {
            LambdaQueryWrapper<MdmMaterialInfo> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(MdmMaterialInfo::getFactoryCode, request.getFactoryCode());
            queryWrapper.eq(MdmMaterialInfo::getStatus, "1");
            
            List<MdmMaterialInfo> materialInfoList = mdmMaterialInfoMapper.selectList(queryWrapper);
            context.setMaterialInfoList(materialInfoList != null ? materialInfoList : new ArrayList<>());
            log.info("加载物料信息完成，共{}条", context.getMaterialInfoList().size());
        } catch (Exception e) {
            log.error("加载物料信息失败", e);
            context.setMaterialInfoList(new ArrayList<>());
        }
    }

    /**
     * 加载机台在线信息
     */
    private void loadMachineOnlineInfo(ScheduleContext context, ScheduleRequestDTO request) {
        try {
            LambdaQueryWrapper<MdmLhMachineOnlineInfo> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(MdmLhMachineOnlineInfo::getFactoryCode, request.getFactoryCode());
            
            List<MdmLhMachineOnlineInfo> machineOnlineInfoList = mdmLhMachineOnlineInfoMapper.selectList(queryWrapper);
            context.setMachineOnlineInfoList(machineOnlineInfoList != null ? machineOnlineInfoList : new ArrayList<>());
            log.info("加载机台在线信息完成，共{}条", context.getMachineOnlineInfoList().size());
        } catch (Exception e) {
            log.error("加载机台在线信息失败", e);
            context.setMachineOnlineInfoList(new ArrayList<>());
        }
    }

    /**
     * 加载指定机台
     */
    private void loadSpecifyMachine(ScheduleContext context, ScheduleRequestDTO request) {
        try {
            LambdaQueryWrapper<LhSpecifyMachine> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(LhSpecifyMachine::getFactoryCode, request.getFactoryCode());
            queryWrapper.eq(LhSpecifyMachine::getStatus, "1");
            
            List<LhSpecifyMachine> specifyMachineList = lhSpecifyMachineMapper.selectList(queryWrapper);
            context.setSpecifyMachineList(specifyMachineList != null ? specifyMachineList : new ArrayList<>());
            log.info("加载指定机台完成，共{}条", context.getSpecifyMachineList().size());
        } catch (Exception e) {
            log.error("加载指定机台失败", e);
            context.setSpecifyMachineList(new ArrayList<>());
        }
    }

    /**
     * 加载修模具信息
     */
    private void loadRepairCapsule(ScheduleContext context, ScheduleRequestDTO request) {
        try {
            LambdaQueryWrapper<MdmLhRepairCapsule> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(MdmLhRepairCapsule::getFactoryCode, request.getFactoryCode());
            queryWrapper.eq(MdmLhRepairCapsule::getRepairStatus, "维修中");
            
            List<MdmLhRepairCapsule> repairCapsuleList = mdmLhRepairCapsuleMapper.selectList(queryWrapper);
            context.setRepairCapsuleList(repairCapsuleList != null ? repairCapsuleList : new ArrayList<>());
            log.info("加载修模具信息完成，共{}条", context.getRepairCapsuleList().size());
        } catch (Exception e) {
            log.error("加载修模具信息失败", e);
            context.setRepairCapsuleList(new ArrayList<>());
        }
    }

    /**
     * 加载维保计划
     */
    private void loadMaintenancePlan(ScheduleContext context, ScheduleRequestDTO request) {
        try {
            LambdaQueryWrapper<MdmDevMaintenancePlan> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(MdmDevMaintenancePlan::getFactoryCode, request.getFactoryCode());
            queryWrapper.in(MdmDevMaintenancePlan::getPlanStatus, "待执行", "执行中");
            
            List<MdmDevMaintenancePlan> maintenancePlanList = mdmDevMaintenancePlanMapper.selectList(queryWrapper);
            context.setMaintenancePlanList(maintenancePlanList != null ? maintenancePlanList : new ArrayList<>());
            log.info("加载维保计划完成，共{}条", context.getMaintenancePlanList().size());
        } catch (Exception e) {
            log.error("加载维保计划失败", e);
            context.setMaintenancePlanList(new ArrayList<>());
        }
    }
}
