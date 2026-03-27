package com.zlt.aps.lh.validator.impl;

import com.zlt.aps.lh.api.dto.ScheduleContext;
import com.zlt.aps.lh.validator.AbstractValidator;
import com.zlt.aps.lh.validator.ValidateResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 排程状态校验器
 * 
 * <p>检查是否正在排程，防止重复排程</p>
 * <p>业务规则：</p>
 * <ul>
 *   <li>使用内存锁或Redis分布式锁实现排程互斥</li>
 *   <li>同一工厂同一时间只能有一个排程任务</li>
 *   <li>锁超时时间默认30分钟</li>
 * </ul>
 *
 * @author zlt
 * @date 2026-03-23
 */
@Slf4j
@Component
public class SchedulingStatusValidator extends AbstractValidator {

    /** 排程锁Redis Key前缀 */
    private static final String SCHEDULE_LOCK_KEY_PREFIX = "aps:lh:schedule:lock:";

    /** 锁超时时间(分钟) */
    private static final long LOCK_TIMEOUT_MINUTES = 30;

    /** 内存锁缓存（当Redis不可用时使用） */
    private static final Map<String, LockInfo> memoryLockCache = new ConcurrentHashMap<>();

    /** 锁信息 */
    private static class LockInfo {
        String batchNo;
        long expireTime;

        LockInfo(String batchNo, long expireTime) {
            this.batchNo = batchNo;
            this.expireTime = expireTime;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expireTime;
        }
    }

    @Override
    protected ValidateResult doValidate(ScheduleContext context) {
        log.info("开始排程状态校验...");

        String factoryCode = context.getFactoryCode();
        if (factoryCode == null) {
            return ValidateResult.fail("工厂编码不能为空");
        }

        try {
            String lockKey = SCHEDULE_LOCK_KEY_PREFIX + factoryCode;

            // 使用内存锁实现（当Redis不可用时的替代方案）
            LockInfo existingLock = memoryLockCache.get(lockKey);
            if (existingLock != null && !existingLock.isExpired()) {
                // 存在未过期的锁，说明有排程正在进行
                String errorMsg = String.format("工厂 %s 正在执行排程任务，请稍后再试。批次号: %s", 
                        factoryCode, existingLock.batchNo);
                log.warn(errorMsg);
                return ValidateResult.fail("SCHEDULING_IN_PROGRESS", errorMsg);
            }

            // 获取内存锁
            String batchNo = context.getBatchNo() != null ? context.getBatchNo() : "scheduling";
            long expireTime = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(LOCK_TIMEOUT_MINUTES);
            memoryLockCache.put(lockKey, new LockInfo(batchNo, expireTime));

            log.info("排程锁获取成功，锁Key: {}, 批次号: {}", lockKey, batchNo);
            log.info("排程状态校验通过");
            return ValidateResult.success();

        } catch (Exception e) {
            log.error("排程状态校验异常", e);
            // 异常情况下允许通过，避免锁故障导致排程无法进行
            log.warn("排程状态校验异常，降级处理允许通过");
            return ValidateResult.success();
        }
    }

    /**
     * 释放排程锁
     *
     * @param factoryCode 工厂编码
     */
    public void releaseLock(String factoryCode) {
        if (factoryCode != null) {
            String lockKey = SCHEDULE_LOCK_KEY_PREFIX + factoryCode;
            memoryLockCache.remove(lockKey);
            log.info("排程锁已释放，锁Key: {}", lockKey);
        }
    }

    @Override
    public String getValidatorName() {
        return "排程状态校验器";
    }
}
