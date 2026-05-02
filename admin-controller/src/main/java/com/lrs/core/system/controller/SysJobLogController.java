package com.lrs.core.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lrs.common.annotation.OperateLog;
import com.lrs.common.enums.BusinessType;
import com.lrs.common.utils.SecurityContextHolder;
import com.lrs.common.vo.R;
import com.lrs.core.base.BaseController;
import com.lrs.core.system.dto.BaseDto;
import com.lrs.core.system.entity.SysJobLog;
import com.lrs.core.system.service.ISysJobLogService;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

@Validated
@Controller
@RequestMapping("/system/jobLog")
public class SysJobLogController extends BaseController {

    @Resource
    private ISysJobLogService sysJobLogService;

    @SaCheckPermission(value = {"system:jobLog:list", "system:jobLog:list:view"}, mode = SaMode.OR)
    @GetMapping("/page")
    public String page() {
        return "system/jobLog";
    }

    @SaCheckPermission(value = {"system:jobLog:list", "system:jobLog:list:view"}, mode = SaMode.OR)
    @PostMapping("/list")
    @ResponseBody
    public R list(@RequestBody BaseDto dto) {
        Page<SysJobLog> jobLogPage = sysJobLogService.getPage(
                new Page<>(SecurityContextHolder.getPageNo(), SecurityContextHolder.getPageSize()), dto);
        return R.ok(jobLogPage);
    }

    @OperateLog(title = "定时任务日志", businessType = BusinessType.DELETE)
    @SaCheckPermission("system:jobLog:list:del")
    @GetMapping("/del")
    @ResponseBody
    public R del(Long id) {
        return R.ok(sysJobLogService.del(id));
    }

    @OperateLog(title = "定时任务日志", businessType = BusinessType.DELETE)
    @SaCheckPermission("system:jobLog:list:del")
    @PostMapping("/batchDel")
    @ResponseBody
    public R batchDel(@RequestBody List<Long> ids) {
        return R.ok(sysJobLogService.batchDel(ids));
    }

    @OperateLog(title = "定时任务日志", businessType = BusinessType.CLEAN)
    @SaCheckPermission("system:jobLog:list:clean")
    @PostMapping("/clean")
    @ResponseBody
    public R clean() {
        sysJobLogService.clean();
        return R.ok();
    }
}
