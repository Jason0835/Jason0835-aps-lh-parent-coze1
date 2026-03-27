package com.zlt.aps.lh.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.service.ILhScheduleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

/**
 * 硫化排程控制器
 *
 * @author zlt
 * @date 2026-03-23
 */
@Api("硫化排程接口")
@Slf4j
@RestController
@RequestMapping("/lh/schedule")
public class LhScheduleController {

    @Autowired
    private ILhScheduleService scheduleService;

    /**
     * 执行硫化排程
     *
     * @param scheduleDate 排程日期(可选，默认T+2)
     * @return 排程结果
     */
    @ApiOperation("执行硫化排程")
    @PostMapping("/execute")
    public AjaxResult executeSchedule(
            @ApiParam("排程日期") 
            @RequestParam(value = "scheduleDate", required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd") Date scheduleDate) {
        
        log.info("接收排程请求，日期: {}", scheduleDate);
        
        ScheduleContext context = scheduleService.executeSchedule(scheduleDate);
        
        if (context.getErrorMessage() != null) {
            return AjaxResult.error(context.getErrorMessage());
        }
        
        return AjaxResult.success("排程完成", context);
    }

    /**
     * 执行硫化排程(指定工厂)
     *
     * @param factoryCode 工厂编码
     * @param scheduleDate 排程日期(可选)
     * @return 排程结果
     */
    @ApiOperation("执行硫化排程(指定工厂)")
    @PostMapping("/execute/{factoryCode}")
    public AjaxResult executeScheduleByFactory(
            @ApiParam("工厂编码") 
            @PathVariable("factoryCode") String factoryCode,
            @ApiParam("排程日期") 
            @RequestParam(value = "scheduleDate", required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd") Date scheduleDate) {
        
        log.info("接收排程请求，工厂: {}, 日期: {}", factoryCode, scheduleDate);
        
        ScheduleContext context = scheduleService.executeSchedule(factoryCode, scheduleDate);
        
        if (context.getErrorMessage() != null) {
            return AjaxResult.error(context.getErrorMessage());
        }
        
        return AjaxResult.success("排程完成", context);
    }

    /**
     * 发布排程结果
     *
     * @param batchNo 批次号
     * @return 发布结果
     */
    @ApiOperation("发布排程结果")
    @PostMapping("/publish/{batchNo}")
    public AjaxResult publishSchedule(
            @ApiParam("批次号") 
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
    @ApiOperation("取消排程")
    @PostMapping("/cancel/{batchNo}")
    public AjaxResult cancelSchedule(
            @ApiParam("批次号") 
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
    @ApiOperation("查询排程状态")
    @GetMapping("/status/{batchNo}")
    public AjaxResult getScheduleStatus(
            @ApiParam("批次号") 
            @PathVariable("batchNo") String batchNo) {
        
        String status = scheduleService.getScheduleStatus(batchNo);
        return AjaxResult.success(status);
    }
}
