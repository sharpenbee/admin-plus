package com.lrs.core.system.scheduler;

import cn.hutool.cron.CronUtil;
import cn.hutool.cron.task.Task;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lrs.common.constant.SystemConst;
import com.lrs.common.exception.ServiceException;
import com.lrs.core.system.entity.SysJob;
import com.lrs.core.system.entity.SysJobLog;
import com.lrs.core.system.service.ISysJobLogService;
import com.lrs.core.system.service.ISysJobService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Slf4j
@Component
public class TaskSchedulerManager {

    private final Map<String, ReentrantLock> jobLocks = new ConcurrentHashMap<>();

    private final ISysJobLogService jobLogService;

    public TaskSchedulerManager(ISysJobLogService jobLogService) {
        this.jobLogService = jobLogService;
    }

    @PostConstruct
    public void init() {
        CronUtil.setMatchSecond(true);
        CronUtil.start();
        log.info("定时任务调度器已启动");
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        log.info("应用启动完成，开始恢复运行中的定时任务...");
        try {
            ISysJobService sysJobService = SpringUtil.getBean(ISysJobService.class);
            List<SysJob> runningJobs = sysJobService.list(
                    new LambdaQueryWrapper<SysJob>()
                            .eq(SysJob::getStatus, SystemConst.JobStatus.RUNNING)
            );
            
            if (runningJobs.isEmpty()) {
                log.info("没有需要恢复的运行中任务");
                return;
            }
            
            int recoveredCount = 0;
            for (SysJob job : runningJobs) {
                try {
                    startJob(job);
                    log.info("已恢复任务: [{}], Cron: {}", job.getJobName(), job.getCronExpression());
                    recoveredCount++;
                } catch (Exception e) {
                    log.error("恢复任务 [{}] 失败: {}", job.getJobName(), e.getMessage(), e);
                }
            }
            log.info("定时任务恢复完成，共恢复 {} 个任务", recoveredCount);
        } catch (Exception e) {
            log.error("恢复定时任务时发生错误: {}", e.getMessage(), e);
        }
    }

    @PreDestroy
    public void destroy() {
        CronUtil.stop();
        log.info("定时任务调度器已停止");
    }

    public void startJob(SysJob job) {
        String jobIdStr = String.valueOf(job.getId());
        if (CronUtil.getScheduler().getTask(jobIdStr) != null) {
            throw new ServiceException("任务 [" + job.getJobName() + "] 已在运行中");
        }

        Task task = createTask(job);
        String cron = job.getCronExpression();
        try {
            CronUtil.schedule(jobIdStr, cron, task);
            log.info("任务 [{}] 已启动，Cron表达式: {}", job.getJobName(), cron);
        } catch (Exception e) {
            log.error("启动任务 [{}] 失败: {}", job.getJobName(), e.getMessage(), e);
            throw new ServiceException("启动任务失败: " + e.getMessage());
        }
    }

    public void stopJob(SysJob job) {
        String jobIdStr = String.valueOf(job.getId());
        boolean removed = CronUtil.remove(jobIdStr);
        if (removed) {
            log.info("任务 [{}] 已停止", job.getJobName());
        }
    }

    public void runJobOnce(SysJob job) {
        Task task = createTask(job);
        new Thread(() -> {
            task.execute();
        }, "job-" + job.getId() + "-once").start();
        log.info("任务 [{}] 已触发执行一次", job.getJobName());
    }

    private Task createTask(SysJob job) {
        return () -> {
            String jobIdStr = String.valueOf(job.getId());
            ReentrantLock lock = jobLocks.computeIfAbsent(jobIdStr, k -> new ReentrantLock());

            if (job.getIsConcurrent() != null && job.getIsConcurrent() == SystemConst.JobConcurrent.DISALLOW) {
                if (!lock.tryLock()) {
                    log.warn("任务 [{}] 正在执行中，跳过本次执行", job.getJobName());
                    return;
                }
            } else {
                lock.lock();
            }

            long startTime = 0;
            Integer executeStatus = SystemConst.JobLogStatus.SUCCESS;
            String errorMsg = null;
            LocalDateTime executeTime = null;

            try {
                startTime = System.currentTimeMillis();
                executeTime = LocalDateTime.now();
                doExecute(job);
                log.info("任务 [{}] 执行完成", job.getJobName());
            } catch (Exception e) {
                executeStatus = SystemConst.JobLogStatus.FAIL;
                errorMsg = e.getMessage();
                log.error("任务 [{}] 执行失败: {}", job.getJobName(), e.getMessage(), e);
            } finally {
                try {
                    long costTime = System.currentTimeMillis() - startTime;
                    saveJobLog(job, executeTime, executeStatus, errorMsg, costTime);
                } catch (Exception logEx) {
                    log.error("记录任务日志失败: {}", logEx.getMessage());
                }
                lock.unlock();
            }
        };
    }

    private void saveJobLog(SysJob job, LocalDateTime executeTime, Integer status, String errorMsg, long costTime) {
        SysJobLog jobLog = new SysJobLog();
        jobLog.setJobId(job.getId());
        jobLog.setJobName(job.getJobName());
        jobLog.setExecuteClass(job.getExecuteClass());
        jobLog.setCronExpression(job.getCronExpression());
        jobLog.setExecuteTime(executeTime);
        jobLog.setExecuteStatus(status);
        jobLog.setErrorMsg(errorMsg != null && errorMsg.length() > 2000 ? errorMsg.substring(0, 2000) : errorMsg);
        jobLog.setCostTime(costTime);
        jobLog.setCreateTime(LocalDateTime.now());

        try {
            ISysJobLogService logService = SpringUtil.getBean(ISysJobLogService.class);
            logService.save(jobLog);
        } catch (Exception e) {
            log.error("保存任务日志失败: {}", e.getMessage());
        }
    }

    private void doExecute(SysJob job) throws Exception {
        Class<?> clazz = Class.forName(job.getExecuteClass());
        Object target = SpringUtil.getBean(clazz);
        String methodName = job.getMethodName();
        if (methodName == null || methodName.isEmpty()) {
            methodName = "execute";
        }

        Method method;
        Object[] params = null;

        if (job.getMethodParams() != null && !job.getMethodParams().isEmpty()) {
            String[] paramStrs = job.getMethodParams().split(",");
            params = new Object[paramStrs.length];
            Class<?>[] paramTypes = new Class<?>[paramStrs.length];
            for (int i = 0; i < paramStrs.length; i++) {
                params[i] = paramStrs[i].trim();
                paramTypes[i] = String.class;
            }
            method = clazz.getMethod(methodName, paramTypes);
        } else {
            method = clazz.getMethod(methodName);
        }

        method.invoke(target, params);
        log.info("任务 [{}] 执行完成", job.getJobName());
    }

    public boolean isJobRunning(Long jobId) {
        return CronUtil.getScheduler().getTask(String.valueOf(jobId)) != null;
    }
}
