package com.lrs.core.system.service.impl;

import cn.hutool.core.io.FileUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lrs.common.enums.ApiResultEnum;
import com.lrs.common.exception.ServiceException;
import com.lrs.common.utils.ImgUtil;
import com.lrs.common.utils.SecurityContextHolder;
import com.lrs.common.utils.date.DateUtil;
import com.lrs.core.config.CommonConfig;
import com.lrs.core.system.dto.BaseDto;
import com.lrs.core.system.entity.SysFile;
import com.lrs.core.system.mapper.SysFileMapper;
import com.lrs.core.system.service.ISysFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 文件上传记录表 服务实现类
 * </p>
 *
 * @author rstyro
 * @since 2026-05-03
 */
@Slf4j
@Service
public class SysFileServiceImpl extends ServiceImpl<SysFileMapper, SysFile> implements ISysFileService {

    @Resource
    private CommonConfig.UploadConfig uploadConfig;

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    private static final List<String> IMAGE_EXTENSIONS = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp", "webp", "svg"
    );

    @Override
    public SysFile uploadFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new ServiceException(ApiResultEnum.ERROR_IO, "上传文件不能为空");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new ServiceException(ApiResultEnum.ERROR_IO, "文件大小不能超过10MB");
        }

        String originalName = file.getOriginalFilename();
        String suffixName = "";
        String storageName;
        
        int lastDotIndex = Objects.requireNonNull(originalName).lastIndexOf(".");
        if (lastDotIndex > 0 && lastDotIndex < originalName.length() - 1) {
            suffixName = originalName.substring(lastDotIndex + 1).toLowerCase();
            storageName = System.currentTimeMillis() + "." + suffixName;
        } else {
            storageName = String.valueOf(System.currentTimeMillis());
        }
        
        String folder = "/" + DateUtil.getDays() + "/";
        String storagePath = folder + storageName;
        String fullPath = uploadConfig.getRoot() + storagePath;

        File dest = ImgUtil.createFile(fullPath);
        if (dest == null) {
            throw new ServiceException(ApiResultEnum.ERROR_IO, "创建文件失败");
        }

        try {
            file.transferTo(dest);
        } catch (IOException e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            throw new ServiceException(ApiResultEnum.ERROR_IO);
        }

        SysFile sysFile = new SysFile();
        sysFile.setOriginalName(originalName);
        sysFile.setStorageName(storageName);
        sysFile.setStoragePath(storagePath);
        sysFile.setFileType(getFileType(suffixName));
        sysFile.setFileSize(file.getSize());
        sysFile.setFileSuffix(StringUtils.hasText(suffixName) ? suffixName : null);

        save(sysFile);

        sysFile.setAccessUrl("/system/file/access/" + sysFile.getId());
        updateById(sysFile);

        return sysFile;
    }

    @Override
    public Page<SysFile> getFilePage(Page<SysFile> page, BaseDto dto) {
        LambdaQueryWrapper<SysFile> queryWrapper = new LambdaQueryWrapper<>();
        
        if (!ObjectUtils.isEmpty(dto.getCategoryId())) {
            queryWrapper.eq(SysFile::getCategoryId, dto.getCategoryId());
        }
        
        if (!ObjectUtils.isEmpty(dto.getKeyword())) {
            queryWrapper.and(wrapper -> 
                wrapper.like(SysFile::getOriginalName, dto.getKeyword())
                    .or().like(SysFile::getFileType, dto.getKeyword())
            );
        }
        
        queryWrapper.orderByDesc(SysFile::getCreateTime);
        return page(page, queryWrapper);
    }

    @Override
    public SysFile uploadFileWithCategory(MultipartFile file, Long categoryId) {
        SysFile sysFile = uploadFile(file);
        if (categoryId != null) {
            sysFile.setCategoryId(categoryId);
            updateById(sysFile);
        }
        return sysFile;
    }

    @Override
    public boolean updateFileCategory(Long fileId, Long categoryId) {
        SysFile sysFile = getById(fileId);
        if (sysFile == null) {
            throw new ServiceException(ApiResultEnum.ERROR_PARAM, "文件不存在");
        }
        sysFile.setCategoryId(categoryId);
        return updateById(sysFile);
    }

    @Override
    public boolean deleteFile(Long id) {
        SysFile sysFile = getById(id);
        if (sysFile == null) {
            throw new ServiceException(ApiResultEnum.ERROR_IO, "文件不存在");
        }

        String fullPath = getFullStoragePath(sysFile);
        boolean dbDeleted = removeById(id);

        if (dbDeleted) {
            File file = new File(fullPath);
            if (file.exists()) {
                boolean fileDeleted = file.delete();
                if (!fileDeleted) {
                    log.warn("物理文件删除失败: {}", fullPath);
                }
            }
        }

        return dbDeleted;
    }

    @Override
    public boolean batchDeleteFile(List<Long> ids) {
        List<SysFile> files = listByIds(ids);
        if (files.isEmpty()) {
            return true;
        }

        boolean dbDeleted = removeByIds(ids);

        if (dbDeleted) {
            for (SysFile sysFile : files) {
                String fullPath = getFullStoragePath(sysFile);
                File file = new File(fullPath);
                if (file.exists()) {
                    boolean fileDeleted = file.delete();
                    if (!fileDeleted) {
                        log.warn("物理文件删除失败: {}", fullPath);
                    }
                }
            }
        }

        return dbDeleted;
    }

    @Override
    public String getFullStoragePath(SysFile sysFile) {
        return uploadConfig.getRoot() + sysFile.getStoragePath();
    }

    @Override
    public boolean isImageFile(String fileSuffix) {
        if (!StringUtils.hasText(fileSuffix)) {
            return false;
        }
        return IMAGE_EXTENSIONS.contains(fileSuffix.toLowerCase());
    }

    private String getFileType(String suffix) {
        if (isImageFile(suffix)) {
            return "image";
        }
        return "file";
    }
}
