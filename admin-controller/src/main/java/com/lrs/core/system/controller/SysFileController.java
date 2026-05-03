package com.lrs.core.system.controller;


import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lrs.common.annotation.OperateLog;
import com.lrs.common.enums.BusinessType;
import com.lrs.common.utils.SecurityContextHolder;
import com.lrs.common.vo.R;
import com.lrs.core.base.BaseController;
import com.lrs.core.config.CommonConfig;
import com.lrs.core.system.dto.BaseDto;
import com.lrs.core.system.entity.SysFile;
import com.lrs.core.system.service.ISysFileService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.util.FileCopyUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * <p>
 * 文件上传记录表 前端控制器
 * </p>
 *
 * @author rstyro
 * @since 2026-05-03
 */
@Slf4j
@Validated
@Controller
@RequestMapping("/system/file")
public class SysFileController extends BaseController {

    @Resource
    private ISysFileService sysFileService;

    @Resource
    private CommonConfig.UploadConfig uploadConfig;

    /**
     * 列表页
     */
    @SaCheckPermission(value = {"system:file:list","system:file:list:view"},mode = SaMode.OR)
    @GetMapping("/page")
    public String page() {
        return "system/file";
    }

    /**
     * 分页查询文件列表
     */
    @SaCheckPermission(value = {"system:file:list","system:file:list:view"},mode = SaMode.OR)
    @PostMapping("/list")
    @ResponseBody
    public R<Page<SysFile>> list(@RequestBody BaseDto dto) {
        Page<SysFile> filePage = sysFileService.getFilePage(
                new Page<>(SecurityContextHolder.getPageNo(), SecurityContextHolder.getPageSize()), 
                dto
        );
        return R.ok(filePage);
    }

    /**
     * 上传文件
     */
    @OperateLog(title = "文件管理", businessType = BusinessType.INSERT)
    @SaCheckPermission("system:file:list:add")
    @PostMapping("/upload")
    @ResponseBody
    public R<SysFile> upload(@RequestParam(value = "file") MultipartFile file,
                              @RequestParam(value = "categoryId", required = false) Long categoryId) {
        SysFile sysFile;
        if (categoryId != null) {
            sysFile = sysFileService.uploadFileWithCategory(file, categoryId);
        } else {
            sysFile = sysFileService.uploadFile(file);
        }
        return R.ok(sysFile);
    }

    /**
     * 更新文件分类
     */
    @OperateLog(title = "文件管理", businessType = BusinessType.UPDATE)
    @SaCheckPermission("system:file:list:edit")
    @PostMapping("/updateCategory")
    @ResponseBody
    public R<Boolean> updateCategory(@RequestParam Long fileId,
                                      @RequestParam(required = false) Long categoryId) {
        boolean result = sysFileService.updateFileCategory(fileId, categoryId);
        return R.ok(result);
    }

    /**
     * 批量更新文件分类
     */
    @OperateLog(title = "文件管理", businessType = BusinessType.UPDATE)
    @SaCheckPermission("system:file:list:edit")
    @PostMapping("/batchUpdateCategory")
    @ResponseBody
    public R<Boolean> batchUpdateCategory(@RequestBody BaseDto dto) {
        if (dto.getIds() == null || dto.getIds().isEmpty()) {
            return R.fail("请选择要更新的文件");
        }
        for (Long fileId : dto.getIds()) {
            sysFileService.updateFileCategory(fileId, dto.getCategoryId());
        }
        return R.ok(true);
    }

    /**
     * 根据文件ID获取文件信息
     */
    @SaCheckPermission(value = {"system:file:list","system:file:list:view"},mode = SaMode.OR)
    @GetMapping("/info/{id}")
    @ResponseBody
    public R<SysFile> info(@PathVariable Long id) {
        SysFile sysFile = sysFileService.getById(id);
        if (sysFile == null) {
            return R.fail("文件不存在");
        }
        return R.ok(sysFile);
    }

    /**
     * 预览图片或下载文件
     */
    @GetMapping("/access/{id}")
    public void access(@PathVariable Long id, HttpServletResponse response) throws IOException {
        SysFile sysFile = sysFileService.getById(id);
        if (sysFile == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String fullPath = sysFileService.getFullStoragePath(sysFile);
        File file = new File(fullPath);
        
        if (!file.exists()) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        boolean isImage = sysFileService.isImageFile(sysFile.getFileSuffix());
        
        if (isImage) {
            response.setContentType(getContentType(sysFile.getFileSuffix()));
        } else {
            response.setContentType("application/octet-stream");
            String encodedFileName = URLEncoder.encode(sysFile.getOriginalName(), StandardCharsets.UTF_8)
                    .replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition", "attachment; filename=" + encodedFileName);
        }

        response.setContentLengthLong(file.length());
        
        try (FileInputStream fis = new FileInputStream(file);
             OutputStream os = response.getOutputStream()) {
            FileCopyUtils.copy(fis, os);
        }
    }

    /**
     * 删除文件
     */
    @OperateLog(title = "文件管理", businessType = BusinessType.DELETE)
    @SaCheckPermission("system:file:list:del")
    @GetMapping("/del")
    @ResponseBody
    public R<Boolean> del(Long id) {
        boolean result = sysFileService.deleteFile(id);
        return R.ok(result);
    }

    /**
     * 批量删除文件
     */
    @OperateLog(title = "文件管理", businessType = BusinessType.DELETE)
    @SaCheckPermission("system:file:list:del")
    @PostMapping("/batchDel")
    @ResponseBody
    public R<Boolean> batchDel(@RequestBody List<Long> ids) {
        boolean result = sysFileService.batchDeleteFile(ids);
        return R.ok(result);
    }

    private String getContentType(String fileSuffix) {
        if (fileSuffix == null) {
            return "application/octet-stream";
        }
        String suffix = fileSuffix.toLowerCase();
        switch (suffix) {
            case "png":
                return "image/png";
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "gif":
                return "image/gif";
            case "bmp":
                return "image/bmp";
            case "webp":
                return "image/webp";
            case "svg":
                return "image/svg+xml";
            default:
                return "application/octet-stream";
        }
    }
}
