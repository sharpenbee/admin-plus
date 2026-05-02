package com.lrs.core.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lrs.core.system.dto.BaseDto;
import com.lrs.core.system.entity.SysJobLog;

import java.util.List;

public interface ISysJobLogService extends IService<SysJobLog> {

    Page<SysJobLog> getPage(Page page, BaseDto dto);

    boolean del(Long id);

    boolean batchDel(List<Long> ids);

    void clean();
}
