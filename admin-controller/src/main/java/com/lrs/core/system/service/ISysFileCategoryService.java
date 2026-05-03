package com.lrs.core.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lrs.core.system.entity.SysFileCategory;

import java.util.List;

/**
 * <p>
 * 文件分类表 服务类
 * </p>
 *
 * @author rstyro
 * @since 2026-05-03
 */
public interface ISysFileCategoryService extends IService<SysFileCategory> {

    /**
     * 分页查询分类列表
     * @param page 分页参数
     * @param keyword 关键词
     * @param parentId 父级ID
     * @return 分页结果
     */
    Page<SysFileCategory> getCategoryPage(Page<SysFileCategory> page, String keyword, Long parentId);

    /**
     * 获取树形分类结构
     * @return 树形分类列表
     */
    List<SysFileCategory> getCategoryTree();

    /**
     * 创建分类
     * @param category 分类信息
     * @return 创建结果
     */
    boolean createCategory(SysFileCategory category);

    /**
     * 更新分类
     * @param category 分类信息
     * @return 更新结果
     */
    boolean updateCategory(SysFileCategory category);

    /**
     * 删除分类（会检查是否有子分类或文件）
     * @param id 分类ID
     * @return 删除结果
     */
    boolean deleteCategory(Long id);

    /**
     * 批量删除分类（事务保证原子性，要么全部成功要么全部失败）
     * @param ids 分类ID列表
     * @return 删除结果
     */
    boolean batchDeleteCategory(List<Long> ids);

    /**
     * 检查分类下是否有文件
     * @param categoryId 分类ID
     * @return 是否有文件
     */
    boolean hasFiles(Long categoryId);

    /**
     * 检查分类下是否有子分类
     * @param categoryId 分类ID
     * @return 是否有子分类
     */
    boolean hasChildren(Long categoryId);

    /**
     * 根据父级ID获取子分类
     * @param parentId 父级ID
     * @return 子分类列表
     */
    List<SysFileCategory> getChildren(Long parentId);
}
