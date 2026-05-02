package com.lrs.core.system.service.impl;

import cn.hutool.cron.CronUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lrs.common.constant.SystemConst;
import com.lrs.common.exception.ServiceException;
import com.lrs.core.system.dto.BaseDto;
import com.lrs.core.system.entity.SysJob;
import com.lrs.core.system.mapper.SysJobMapper;
import com.lrs.core.system.scheduler.TaskSchedulerManager;
import com.lrs.core.system.service.ISysJobService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import jakarta.annotation.Resource;
import java.util.List;

@Slf4j
@Service
public class SysJobServiceImpl extends ServiceImpl<SysJobMapper, SysJob> implements ISysJobService {

    @Resource
    private TaskSchedulerManager taskSchedulerManager;

    @Override
    public Page<SysJob> getPage(Page page, BaseDto dto) {
        LambdaQueryWrapper<SysJob> queryWrapper = new LambdaQueryWrapper<>();
        if (!ObjectUtils.isEmpty(dto.getKeyword())) {
            queryWrapper.like(SysJob::getJobName, dto.getKeyword());
        }
        queryWrapper.orderByDesc(SysJob::getCreateTime);
        return page(page, queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean add(SysJob item) {
        checkJobNameExists(item, false);
        item.setStatus(SystemConst.JobStatus.STOPPED);
        if (item.getMethodName() == null || item.getMethodName().isEmpty()) {
            item.setMethodName("execute");
        }
        if (item.getIsConcurrent() == null) {
            item.setIsConcurrent(SystemConst.JobConcurrent.DISALLOW);
        }
        boolean saved = save(item);
        if (saved && item.getStatus() != null && item.getStatus() == SystemConst.JobStatus.RUNNING) {
            taskSchedulerManager.startJob(item);
        }
        return saved;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean edit(SysJob item) {
        SysJob existJob = getById(item.getId());
        if (existJob == null) {
            throw new ServiceException("任务不存在");
        }
        if (!existJob.getJobName().equals(item.getJobName())) {
            checkJobNameExists(item, true);
        }
        if (existJob.getStatus() == SystemConst.JobStatus.RUNNING) {
            taskSchedulerManager.stopJob(existJob);
        }
        boolean updated = updateById(item);
        if (updated && item.getStatus() != null && item.getStatus() == SystemConst.JobStatus.RUNNING) {
            SysJob updatedJob = getById(item.getId());
            taskSchedulerManager.startJob(updatedJob);
        }
        return updated;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean del(Long id) {
        SysJob job = getById(id);
        if (job != null && job.getStatus() == SystemConst.JobStatus.RUNNING) {
            taskSchedulerManager.stopJob(job);
        }
        return removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDel(List<Long> ids) {
        for (Long id : ids) {
            del(id);
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean start(Long id) {
        SysJob job = getById(id);
        if (job == null) {
            throw new ServiceException("任务不存在");
        }
        if (job.getStatus() == SystemConst.JobStatus.RUNNING) {
            throw new ServiceException("任务 [" + job.getJobName() + "] 已在运行中");
        }
        taskSchedulerManager.startJob(job);
        job.setStatus(SystemConst.JobStatus.RUNNING);
        return updateById(job);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean stop(Long id) {
        SysJob job = getById(id);
        if (job == null) {
            throw new ServiceException("任务不存在");
        }
        if (job.getStatus() == SystemConst.JobStatus.STOPPED) {
            throw new ServiceException("任务 [" + job.getJobName() + "] 已处于停止状态");
        }
        taskSchedulerManager.stopJob(job);
        job.setStatus(SystemConst.JobStatus.STOPPED);
        return updateById(job);
    }

    @Override
    public boolean runOnce(Long id) {
        SysJob job = getById(id);
        if (job == null) {
            throw new ServiceException("任务不存在");
        }
        if (job.getStatus() != SystemConst.JobStatus.RUNNING) {
            throw new ServiceException("任务 [" + job.getJobName() + "] 处于停止状态，无法执行");
        }
        taskSchedulerManager.runJobOnce(job);
        return true;
    }

    private void checkJobNameExists(SysJob item, boolean isEdit) {
        LambdaQueryWrapper<SysJob> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysJob::getJobName, item.getJobName());
        if (isEdit) {
            queryWrapper.ne(SysJob::getId, item.getId());
        }
        long count = count(queryWrapper);
        if (count > 0) {
            throw new ServiceException("任务名称 [" + item.getJobName() + "] 已存在");
        }
    }
}
