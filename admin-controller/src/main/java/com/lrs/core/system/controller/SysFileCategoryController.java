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
import com.lrs.core.system.entity.SysFileCategory;
import com.lrs.core.system.service.ISysFileCategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 文件分类表 前端控制器
 * </p>
 *
 * @author rstyro
 * @since 2026-05-03
 */
@Slf4j
@Validated
@Controller
@RequestMapping("/system/file/category")
public class SysFileCategoryController extends BaseController {

    @Resource
    private ISysFileCategoryService sysFileCategoryService;

    /**
     * 列表页
     */
    @SaCheckPermission(value = {"system:file:category:list","system:file:category:list:view"},mode = SaMode.OR)
    @GetMapping("/page")
    public String page() {
        return "system/file_category";
    }

    /**
     * 分页查询分类列表
     */
    @SaCheckPermission(value = {"system:file:category:list","system:file:category:list:view"},mode = SaMode.OR)
    @PostMapping("/list")
    @ResponseBody
    public R<Page<SysFileCategory>> list(@RequestBody BaseDto dto, 
                                          @RequestParam(required = false) Long parentId) {
        Page<SysFileCategory> categoryPage = sysFileCategoryService.getCategoryPage(
                new Page<>(SecurityContextHolder.getPageNo(), SecurityContextHolder.getPageSize()), 
                dto.getKeyword(),
                parentId
        );
        return R.ok(categoryPage);
    }

    /**
     * 获取树形分类结构
     */
    @SaCheckPermission(value = {"system:file:category:list","system:file:category:list:view"},mode = SaMode.OR)
    @GetMapping("/tree")
    @ResponseBody
    public R<List<SysFileCategory>> tree() {
        List<SysFileCategory> categoryTree = sysFileCategoryService.getCategoryTree();
        return R.ok(categoryTree);
    }

    /**
     * 根据分类ID获取分类信息
     */
    @SaCheckPermission(value = {"system:file:category:list","system:file:category:list:view"},mode = SaMode.OR)
    @GetMapping("/info/{id}")
    @ResponseBody
    public R<SysFileCategory> info(@PathVariable Long id) {
        SysFileCategory category = sysFileCategoryService.getById(id);
        if (category == null) {
            return R.fail("分类不存在");
        }
        return R.ok(category);
    }

    /**
     * 新增分类
     */
    @OperateLog(title = "文件分类管理", businessType = BusinessType.INSERT)
    @SaCheckPermission("system:file:category:list:add")
    @PostMapping("/add")
    @ResponseBody
    public R<Boolean> add(@RequestBody SysFileCategory category) {
        boolean result = sysFileCategoryService.createCategory(category);
        return R.ok(result);
    }

    /**
     * 编辑分类
     */
    @OperateLog(title = "文件分类管理", businessType = BusinessType.UPDATE)
    @SaCheckPermission("system:file:category:list:edit")
    @PostMapping("/edit")
    @ResponseBody
    public R<Boolean> edit(@RequestBody SysFileCategory category) {
        boolean result = sysFileCategoryService.updateCategory(category);
        return R.ok(result);
    }

    /**
     * 删除分类
     */
    @OperateLog(title = "文件分类管理", businessType = BusinessType.DELETE)
    @SaCheckPermission("system:file:category:list:del")
    @GetMapping("/del")
    @ResponseBody
    public R<Boolean> del(Long id) {
        boolean result = sysFileCategoryService.deleteCategory(id);
        return R.ok(result);
    }

    /**
     * 批量删除分类（事务保证原子性，要么全部成功要么全部失败）
     */
    @OperateLog(title = "文件分类管理", businessType = BusinessType.DELETE)
    @SaCheckPermission("system:file:category:list:del")
    @PostMapping("/batchDel")
    @ResponseBody
    public R<Boolean> batchDel(@RequestBody List<Long> ids) {
        boolean result = sysFileCategoryService.batchDeleteCategory(ids);
        return R.ok(result);
    }

    /**
     * 检查分类下是否有文件
     */
    @SaCheckPermission(value = {"system:file:category:list","system:file:category:list:view"},mode = SaMode.OR)
    @GetMapping("/checkFiles")
    @ResponseBody
    public R<Boolean> checkFiles(Long categoryId) {
        boolean hasFiles = sysFileCategoryService.hasFiles(categoryId);
        return R.ok(hasFiles);
    }

    /**
     * 获取子分类列表
     */
    @SaCheckPermission(value = {"system:file:category:list","system:file:category:list:view"},mode = SaMode.OR)
    @GetMapping("/children")
    @ResponseBody
    public R<List<SysFileCategory>> children(@RequestParam(defaultValue = "0") Long parentId) {
        List<SysFileCategory> children = sysFileCategoryService.getChildren(parentId);
        return R.ok(children);
    }
}
