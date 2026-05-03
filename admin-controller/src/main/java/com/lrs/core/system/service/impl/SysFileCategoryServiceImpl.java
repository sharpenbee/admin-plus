package com.lrs.core.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lrs.common.enums.ApiResultEnum;
import com.lrs.common.exception.ServiceException;
import com.lrs.core.system.entity.SysFileCategory;
import com.lrs.core.system.mapper.SysFileCategoryMapper;
import com.lrs.core.system.service.ISysFileCategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 文件分类表 服务实现类
 * </p>
 *
 * @author rstyro
 * @since 2026-05-03
 */
@Slf4j
@Service
public class SysFileCategoryServiceImpl extends ServiceImpl<SysFileCategoryMapper, SysFileCategory> implements ISysFileCategoryService {

    @Override
    public Page<SysFileCategory> getCategoryPage(Page<SysFileCategory> page, String keyword, Long parentId) {
        LambdaQueryWrapper<SysFileCategory> queryWrapper = new LambdaQueryWrapper<>();
        
        if (parentId != null) {
            queryWrapper.eq(SysFileCategory::getParentId, parentId);
        }
        
        if (StringUtils.hasText(keyword)) {
            queryWrapper.like(SysFileCategory::getName, keyword)
                    .or().like(SysFileCategory::getDescription, keyword);
        }
        
        queryWrapper.orderByAsc(SysFileCategory::getSortNum)
                .orderByAsc(SysFileCategory::getId);
        
        Page<SysFileCategory> pageResult = page(page, queryWrapper);
        
        for (SysFileCategory category : pageResult.getRecords()) {
            category.setFileCount(baseMapper.countFilesByCategoryId(category.getId()));
        }
        
        return pageResult;
    }

    @Override
    public List<SysFileCategory> getCategoryTree() {
        List<SysFileCategory> topCategories = list(new LambdaQueryWrapper<SysFileCategory>()
                .eq(SysFileCategory::getParentId, 0L)
                .orderByAsc(SysFileCategory::getSortNum)
                .orderByAsc(SysFileCategory::getId));
        
        return buildCategoryTree(topCategories);
    }

    @Override
    public boolean createCategory(SysFileCategory category) {
        if (!StringUtils.hasText(category.getName())) {
            throw new ServiceException(ApiResultEnum.ERROR_PARAM, "分类名称不能为空");
        }
        
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        
        if (category.getSortNum() == null) {
            category.setSortNum(0);
        }
        
        if (category.getParentId() > 0) {
            SysFileCategory parent = getById(category.getParentId());
            if (parent == null) {
                throw new ServiceException(ApiResultEnum.ERROR_PARAM, "父级分类不存在");
            }
        }
        
        return save(category);
    }

    @Override
    public boolean updateCategory(SysFileCategory category) {
        SysFileCategory existing = getById(category.getId());
        if (existing == null) {
            throw new ServiceException(ApiResultEnum.ERROR_PARAM, "分类不存在");
        }
        
        if (category.getParentId() != null && category.getParentId() > 0) {
            if (category.getParentId().equals(category.getId())) {
                throw new ServiceException(ApiResultEnum.ERROR_PARAM, "不能将自己设为父级分类");
            }
            
            SysFileCategory parent = getById(category.getParentId());
            if (parent == null) {
                throw new ServiceException(ApiResultEnum.ERROR_PARAM, "父级分类不存在");
            }
        }
        
        return updateById(category);
    }

    @Override
    public boolean deleteCategory(Long id) {
        SysFileCategory category = getById(id);
        if (category == null) {
            throw new ServiceException(ApiResultEnum.ERROR_PARAM, "分类不存在");
        }
        
        if (hasChildren(id)) {
            throw new ServiceException(ApiResultEnum.ERROR_PARAM, "该分类下存在子分类，无法删除");
        }
        
        if (hasFiles(id)) {
            throw new ServiceException(ApiResultEnum.ERROR_PARAM, "该分类下存在文件，无法删除");
        }
        
        return removeById(id);
    }

    @Override
    public boolean hasFiles(Long categoryId) {
        Long count = baseMapper.countFilesByCategoryId(categoryId);
        return count != null && count > 0;
    }

    @Override
    public boolean hasChildren(Long categoryId) {
        Long count = count(new LambdaQueryWrapper<SysFileCategory>()
                .eq(SysFileCategory::getParentId, categoryId));
        return count != null && count > 0;
    }

    @Override
    public List<SysFileCategory> getChildren(Long parentId) {
        return baseMapper.selectByParentId(parentId);
    }

    private List<SysFileCategory> buildCategoryTree(List<SysFileCategory> categories) {
        return categories.stream()
                .peek(c -> {
                    c.setFileCount(baseMapper.countFilesByCategoryId(c.getId()));
                    List<SysFileCategory> children = getChildren(c.getId());
                    if (!ObjectUtils.isEmpty(children)) {
                        c.setChildren(buildCategoryTree(children));
                    }
                })
                .collect(Collectors.toList());
    }
}
