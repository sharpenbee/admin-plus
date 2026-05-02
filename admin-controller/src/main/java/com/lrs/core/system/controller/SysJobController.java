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
import com.lrs.core.system.entity.SysJob;
import com.lrs.core.system.service.ISysJobService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

@Validated
@Controller
@RequestMapping("/system/job")
public class SysJobController extends BaseController {

    @Resource
    private ISysJobService sysJobService;

    @SaCheckPermission(value = {"system:job:list", "system:job:list:view"}, mode = SaMode.OR)
    @GetMapping("/page")
    public String page() {
        return "system/job";
    }

    @SaCheckPermission(value = {"system:job:list", "system:job:list:view"}, mode = SaMode.OR)
    @PostMapping("/list")
    @ResponseBody
    public R list(@RequestBody BaseDto dto) {
        Page<SysJob> jobPage = sysJobService.getPage(
                new Page<>(SecurityContextHolder.getPageNo(), SecurityContextHolder.getPageSize()), dto);
        return R.ok(jobPage);
    }

    @OperateLog(title = "定时任务管理", businessType = BusinessType.INSERT)
    @SaCheckPermission("system:job:list:add")
    @PostMapping("/add")
    @ResponseBody
    public R add(@RequestBody @Valid SysJob item) {
        return R.ok(sysJobService.add(item));
    }

    @OperateLog(title = "定时任务管理", businessType = BusinessType.UPDATE)
    @SaCheckPermission("system:job:list:edit")
    @PostMapping("/edit")
    @ResponseBody
    public R edit(@RequestBody SysJob item) {
        return R.ok(sysJobService.edit(item));
    }

    @OperateLog(title = "定时任务管理", businessType = BusinessType.DELETE)
    @SaCheckPermission("system:job:list:del")
    @GetMapping("/del")
    @ResponseBody
    public R del(Long id) {
        return R.ok(sysJobService.del(id));
    }

    @OperateLog(title = "定时任务管理", businessType = BusinessType.DELETE)
    @SaCheckPermission("system:job:list:del")
    @PostMapping("/batchDel")
    @ResponseBody
    public R batchDel(@RequestBody List<Long> ids) {
        return R.ok(sysJobService.batchDel(ids));
    }

    @OperateLog(title = "定时任务管理", businessType = BusinessType.OTHER)
    @SaCheckPermission("system:job:list:start")
    @PostMapping("/start")
    @ResponseBody
    public R start(Long id) {
        return R.ok(sysJobService.start(id));
    }

    @OperateLog(title = "定时任务管理", businessType = BusinessType.OTHER)
    @SaCheckPermission("system:job:list:stop")
    @PostMapping("/stop")
    @ResponseBody
    public R stop(Long id) {
        return R.ok(sysJobService.stop(id));
    }

    @OperateLog(title = "定时任务管理", businessType = BusinessType.OTHER)
    @SaCheckPermission("system:job:list:run")
    @PostMapping("/runOnce")
    @ResponseBody
    public R runOnce(Long id) {
        return R.ok(sysJobService.runOnce(id));
    }
}
