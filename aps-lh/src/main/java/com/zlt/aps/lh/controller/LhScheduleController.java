package com.zlt.aps.lh.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.zlt.aps.lh.api.domain.entity.LhMouldChangePlan;
import com.zlt.aps.lh.api.domain.entity.LhScheduleResult;
import com.zlt.aps.lh.api.domain.entity.LhUnscheduledResult;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.api.dto.ScheduleRequestDTO;
import com.zlt.aps.lh.engine.DefaultScheduleProcessor;
import com.zlt.aps.lh.service.ILhScheduleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 硫化排程控制器
 * 
 * <p>提供硫化排程的REST API接口，包括：</p>
 * <ul>
 *   <li>执行排程：输入工厂、日期等参数，执行完整的排程流程</li>
 *   <li>查询结果：查询排程结果、未排产结果、模具交替计划</li>
 *   <li>发布/取消：发布排程结果到MES，或取消排程</li>
 * </ul>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Api(tags = "硫化排程接口")
@Slf4j
@RestController
@RequestMapping("/lh/schedule")
public class LhScheduleController {

    @Autowired
    private ILhScheduleService scheduleService;

    @Autowired
    private DefaultScheduleProcessor scheduleProcessor;

    /**
     * 执行硫化排程
     *
     * @param scheduleDate 排程日期(可选，默认T+2)
     * @return 排程结果
     */
    @ApiOperation(value = "执行硫化排程", notes = "执行完整的硫化排程流程，包括前置校验、数据初始化、排程计算、结果保存")
    @PostMapping("/execute")
    public AjaxResult executeSchedule(
            @ApiParam(value = "排程日期(格式: yyyy-MM-dd，不传默认T+2日)") 
            @RequestParam(value = "scheduleDate", required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd") Date scheduleDate,
            @ApiParam(value = "月计划版本") 
            @RequestParam(value = "monthPlanVersion", required = false) String monthPlanVersion,
            @ApiParam(value = "排产版本") 
            @RequestParam(value = "productionVersion", required = false) String productionVersion) {
        
        log.info("接收排程请求，日期: {}, 月计划版本: {}, 排产版本: {}", 
                scheduleDate, monthPlanVersion, productionVersion);
        
        // 构建请求DTO
        ScheduleRequestDTO request = new ScheduleRequestDTO();
        request.setScheduleDate(scheduleDate);
        request.setMonthPlanVersion(monthPlanVersion);
        request.setProductionVersion(productionVersion);
        
        // 执行排程
        ScheduleContext context = scheduleProcessor.executeFullSchedule(request);
        
        if (context.getErrorMessage() != null) {
            return AjaxResult.error(context.getErrorMessage());
        }
        
        // 返回结果摘要
        AjaxResult result = AjaxResult.success("排程完成");
        result.put("batchNo", context.getBatchNo());
        result.put("scheduleDate", context.getScheduleDate());
        result.put("scheduledCount", context.getScheduleResultList() != null ? 
                context.getScheduleResultList().size() : 0);
        result.put("unscheduledCount", context.getUnscheduledResultList() != null ? 
                context.getUnscheduledResultList().size() : 0);
        result.put("mouldChangeCount", context.getMouldChangePlanList() != null ? 
                context.getMouldChangePlanList().size() : 0);
        
        return result;
    }

    /**
     * 执行硫化排程(指定工厂)
     *
     * @param factoryCode 工厂编码
     * @param scheduleDate 排程日期(可选)
     * @param monthPlanVersion 月计划版本
     * @param productionVersion 排产版本
     * @return 排程结果
     */
    @ApiOperation(value = "执行硫化排程(指定工厂)", notes = "指定工厂执行完整的硫化排程流程")
    @PostMapping("/execute/{factoryCode}")
    public AjaxResult executeScheduleByFactory(
            @ApiParam(value = "工厂编码", required = true) 
            @PathVariable("factoryCode") String factoryCode,
            @ApiParam(value = "排程日期(格式: yyyy-MM-dd，不传默认T+2日)") 
            @RequestParam(value = "scheduleDate", required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd") Date scheduleDate,
            @ApiParam(value = "月计划版本") 
            @RequestParam(value = "monthPlanVersion", required = false) String monthPlanVersion,
            @ApiParam(value = "排产版本") 
            @RequestParam(value = "productionVersion", required = false) String productionVersion) {
        
        log.info("接收排程请求，工厂: {}, 日期: {}, 月计划版本: {}, 排产版本: {}", 
                factoryCode, scheduleDate, monthPlanVersion, productionVersion);
        
        // 构建请求DTO
        ScheduleRequestDTO request = new ScheduleRequestDTO();
        request.setFactoryCode(factoryCode);
        request.setScheduleDate(scheduleDate);
        request.setMonthPlanVersion(monthPlanVersion);
        request.setProductionVersion(productionVersion);
        
        // 执行排程
        ScheduleContext context = scheduleProcessor.executeFullSchedule(request);
        
        if (context.getErrorMessage() != null) {
            return AjaxResult.error(context.getErrorMessage());
        }
        
        // 返回结果摘要
        AjaxResult result = AjaxResult.success("排程完成");
        result.put("batchNo", context.getBatchNo());
        result.put("factoryCode", context.getFactoryCode());
        result.put("scheduleDate", context.getScheduleDate());
        result.put("scheduledCount", context.getScheduleResultList() != null ? 
                context.getScheduleResultList().size() : 0);
        result.put("unscheduledCount", context.getUnscheduledResultList() != null ? 
                context.getUnscheduledResultList().size() : 0);
        result.put("mouldChangeCount", context.getMouldChangePlanList() != null ? 
                context.getMouldChangePlanList().size() : 0);
        
        return result;
    }

    /**
     * 查询排程结果
     *
     * @param batchNo 批次号
     * @return 排程结果列表
     */
    @ApiOperation(value = "查询排程结果", notes = "根据批次号查询排程结果明细")
    @GetMapping("/result/{batchNo}")
    public AjaxResult getScheduleResult(
            @ApiParam(value = "批次号", required = true) 
            @PathVariable("batchNo") String batchNo) {
        
        log.info("查询排程结果，批次号: {}", batchNo);
        
        List<LhScheduleResult> results = scheduleService.getScheduleResult(batchNo);
        return AjaxResult.success(results);
    }

    /**
     * 查询未排产结果
     *
     * @param batchNo 批次号
     * @return 未排产结果列表
     */
    @ApiOperation(value = "查询未排产结果", notes = "根据批次号查询未排产结果明细")
    @GetMapping("/unscheduled/{batchNo}")
    public AjaxResult getUnscheduledResult(
            @ApiParam(value = "批次号", required = true) 
            @PathVariable("batchNo") String batchNo) {
        
        log.info("查询未排产结果，批次号: {}", batchNo);
        
        // TODO: 实现未排产结果查询
        return AjaxResult.success();
    }

    /**
     * 查询模具交替计划
     *
     * @param batchNo 批次号
     * @return 模具交替计划列表
     */
    @ApiOperation(value = "查询模具交替计划", notes = "根据批次号查询模具交替计划")
    @GetMapping("/mouldChange/{batchNo}")
    public AjaxResult getMouldChangePlan(
            @ApiParam(value = "批次号", required = true) 
            @PathVariable("batchNo") String batchNo) {
        
        log.info("查询模具交替计划，批次号: {}", batchNo);
        
        // TODO: 实现模具交替计划查询
        return AjaxResult.success();
    }

    /**
     * 发布排程结果
     *
     * @param batchNo 批次号
     * @return 发布结果
     */
    @ApiOperation(value = "发布排程结果", notes = "将排程结果发布到MES系统")
    @PostMapping("/publish/{batchNo}")
    public AjaxResult publishSchedule(
            @ApiParam(value = "批次号", required = true) 
            @PathVariable("batchNo") String batchNo) {
        
        log.info("接收发布请求，批次号: {}", batchNo);
        
        boolean success = scheduleService.publishScheduleResult(batchNo);
        
        if (success) {
            return AjaxResult.success("发布成功");
        }
        return AjaxResult.error("发布失败");
    }

    /**
     * 取消排程
     *
     * @param batchNo 批次号
     * @return 取消结果
     */
    @ApiOperation(value = "取消排程", notes = "取消指定批次的排程结果")
    @PostMapping("/cancel/{batchNo}")
    public AjaxResult cancelSchedule(
            @ApiParam(value = "批次号", required = true) 
            @PathVariable("batchNo") String batchNo) {
        
        log.info("接收取消请求，批次号: {}", batchNo);
        
        boolean success = scheduleService.cancelSchedule(batchNo);
        
        if (success) {
            return AjaxResult.success("取消成功");
        }
        return AjaxResult.error("取消失败");
    }

    /**
     * 查询排程状态
     *
     * @param batchNo 批次号
     * @return 排程状态
     */
    @ApiOperation(value = "查询排程状态", notes = "查询指定批次的排程状态")
    @GetMapping("/status/{batchNo}")
    public AjaxResult getScheduleStatus(
            @ApiParam(value = "批次号", required = true) 
            @PathVariable("batchNo") String batchNo) {
        
        String status = scheduleService.getScheduleStatus(batchNo);
        return AjaxResult.success(status);
    }

    /**
     * 获取排程参数
     *
     * @param factoryCode 工厂编码
     * @return 参数配置
     */
    @ApiOperation(value = "获取排程参数", notes = "获取指定工厂的排程参数配置")
    @GetMapping("/params/{factoryCode}")
    public AjaxResult getScheduleParams(
            @ApiParam(value = "工厂编码", required = true) 
            @PathVariable("factoryCode") String factoryCode) {
        
        log.info("获取排程参数，工厂: {}", factoryCode);
        
        // TODO: 实现参数查询
        return AjaxResult.success();
    }

    /**
     * 获取班次配置
     *
     * @param scheduleDate 排程日期
     * @return 班次配置列表
     */
    @ApiOperation(value = "获取班次配置", notes = "获取指定日期的8班班次配置")
    @GetMapping("/shifts")
    public AjaxResult getShiftConfigs(
            @ApiParam(value = "排程日期(格式: yyyy-MM-dd)") 
            @RequestParam(value = "scheduleDate", required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd") Date scheduleDate) {
        
        log.info("获取班次配置，日期: {}", scheduleDate);
        
        // TODO: 实现班次配置查询
        return AjaxResult.success();
    }
}
