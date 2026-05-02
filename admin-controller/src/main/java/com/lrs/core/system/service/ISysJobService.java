package com.lrs.core.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lrs.core.system.dto.BaseDto;
import com.lrs.core.system.entity.SysJob;

import java.util.List;

public interface ISysJobService extends IService<SysJob> {

    Page<SysJob> getPage(Page page, BaseDto dto);

    boolean add(SysJob item);

    boolean edit(SysJob item);

    boolean del(Long id);

    boolean batchDel(List<Long> ids);

    boolean start(Long id);

    boolean stop(Long id);

    boolean runOnce(Long id);
}
