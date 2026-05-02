package com.lrs.core.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lrs.core.system.dto.BaseDto;
import com.lrs.core.system.entity.SysJobLog;
import com.lrs.core.system.mapper.SysJobLogMapper;
import com.lrs.core.system.service.ISysJobLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.List;

@Slf4j
@Service
public class SysJobLogServiceImpl extends ServiceImpl<SysJobLogMapper, SysJobLog> implements ISysJobLogService {

    @Override
    public Page<SysJobLog> getPage(Page page, BaseDto dto) {
        LambdaQueryWrapper<SysJobLog> queryWrapper = new LambdaQueryWrapper<>();
        if (!ObjectUtils.isEmpty(dto.getKeyword())) {
            queryWrapper.like(SysJobLog::getJobName, dto.getKeyword());
        }
        queryWrapper.orderByDesc(SysJobLog::getExecuteTime);
        return page(page, queryWrapper);
    }

    @Override
    public boolean del(Long id) {
        return removeById(id);
    }

    @Override
    public boolean batchDel(List<Long> ids) {
        return removeBatchByIds(ids);
    }

    @Override
    public void clean() {
        remove(new LambdaQueryWrapper<>());
    }
}
