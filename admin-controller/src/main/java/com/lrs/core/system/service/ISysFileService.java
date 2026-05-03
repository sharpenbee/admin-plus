package com.lrs.core.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lrs.core.system.dto.BaseDto;
import com.lrs.core.system.entity.SysFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * <p>
 * 文件上传记录表 服务类
 * </p>
 *
 * @author rstyro
 * @since 2026-05-03
 */
public interface ISysFileService extends IService<SysFile> {

    /**
     * 上传文件
     * @param file 上传的文件
     * @return 上传后的文件信息
     */
    SysFile uploadFile(MultipartFile file);

    /**
     * 上传文件到指定分类
     * @param file 上传的文件
     * @param categoryId 分类ID
     * @return 上传后的文件信息
     */
    SysFile uploadFileWithCategory(MultipartFile file, Long categoryId);

    /**
     * 更新文件的分类
     * @param fileId 文件ID
     * @param categoryId 分类ID（null表示移除分类）
     * @return 是否更新成功
     */
    boolean updateFileCategory(Long fileId, Long categoryId);

    /**
     * 分页获取文件列表
     * @param page 分页参数
     * @param dto 查询条件
     * @return 分页结果
     */
    Page<SysFile> getFilePage(Page<SysFile> page, BaseDto dto);

    /**
     * 根据ID删除文件（同时删除物理文件）
     * @param id 文件ID
     * @return 是否删除成功
     */
    boolean deleteFile(Long id);

    /**
     * 批量删除文件（同时删除物理文件）
     * @param ids 文件ID列表
     * @return 是否删除成功
     */
    boolean batchDeleteFile(List<Long> ids);

    /**
     * 获取文件的完整存储路径
     * @param sysFile 文件信息
     * @return 完整路径
     */
    String getFullStoragePath(SysFile sysFile);

    /**
     * 判断是否为图片文件
     * @param fileSuffix 文件后缀
     * @return 是否为图片
     */
    boolean isImageFile(String fileSuffix);
}
