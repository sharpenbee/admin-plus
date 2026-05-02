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
import com.lrs.core.system.entity.Article;
import com.lrs.core.system.service.IArticleService;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/article")
@RequiredArgsConstructor
public class ArticleController extends BaseController {

    private final IArticleService articleService;

    @SaCheckPermission(value = {"article:list", "article:list:view"}, mode = SaMode.OR)
    @PostMapping("/list")
    public R list(@RequestBody BaseDto dto) {
        Page<Article> page = articleService.getPage(new Page<>(SecurityContextHolder.getPageNo(), SecurityContextHolder.getPageSize()), dto);
        return R.ok(page);
    }

    @SaCheckPermission(value = {"article:list", "article:list:view"}, mode = SaMode.OR)
    @GetMapping("/get/{id}")
    public R get(@PathVariable Long id) {
        return R.ok(articleService.getById(id));
    }

    @OperateLog(title = "文章管理", businessType = BusinessType.INSERT)
    @SaCheckPermission("article:list:add")
    @PostMapping("/add")
    public R add(@RequestBody @Valid Article item) {
        return R.ok(articleService.add(item));
    }

    @OperateLog(title = "文章管理", businessType = BusinessType.UPDATE)
    @SaCheckPermission("article:list:edit")
    @PostMapping("/edit")
    public R edit(@RequestBody @Valid Article item) {
        return R.ok(articleService.edit(item));
    }

    @OperateLog(title = "文章管理", businessType = BusinessType.DELETE)
    @SaCheckPermission("article:list:del")
    @GetMapping("/del")
    public R del(Long id) {
        return R.ok(articleService.del(id));
    }

    @OperateLog(title = "文章管理", businessType = BusinessType.DELETE)
    @SaCheckPermission("article:list:del")
    @PostMapping("/batchDel")
    public R batchDel(@RequestBody List<Long> ids) {
        return R.ok(articleService.batchDel(ids));
    }

}
