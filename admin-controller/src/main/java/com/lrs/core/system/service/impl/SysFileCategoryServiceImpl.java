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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.util.*;
import java.util.function.Function;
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
            queryWrapper.and(wrapper -> 
                wrapper.like(SysFileCategory::getName, keyword)
                    .or().like(SysFileCategory::getDescription, keyword)
            );
        }
        
        queryWrapper.orderByAsc(SysFileCategory::getSortNum)
                .orderByAsc(SysFileCategory::getId);
        
        Page<SysFileCategory> pageResult = page(page, queryWrapper);
        
        if (!ObjectUtils.isEmpty(pageResult.getRecords())) {
            List<Long> categoryIds = pageResult.getRecords().stream()
                    .map(SysFileCategory::getId)
                    .collect(Collectors.toList());
            
            Map<Long, Long> fileCountMap = getFileCountMap(categoryIds);
            
            for (SysFileCategory category : pageResult.getRecords()) {
                category.setFileCount(fileCountMap.getOrDefault(category.getId(), 0L));
            }
        }
        
        return pageResult;
    }

    @Override
    public List<SysFileCategory> getCategoryTree() {
        List<SysFileCategory> allCategories = list(new LambdaQueryWrapper<SysFileCategory>()
                .orderByAsc(SysFileCategory::getSortNum)
                .orderByAsc(SysFileCategory::getId));
        
        if (ObjectUtils.isEmpty(allCategories)) {
            return Collections.emptyList();
        }
        
        List<Long> allCategoryIds = allCategories.stream()
                .map(SysFileCategory::getId)
                .collect(Collectors.toList());
        
        Map<Long, Long> fileCountMap = getFileCountMap(allCategoryIds);
        
        Map<Long, SysFileCategory> categoryMap = allCategories.stream()
                .peek(c -> c.setFileCount(fileCountMap.getOrDefault(c.getId(), 0L)))
                .collect(Collectors.toMap(SysFileCategory::getId, Function.identity()));
        
        List<SysFileCategory> topCategories = new ArrayList<>();
        
        for (SysFileCategory category : allCategories) {
            if (category.getParentId() == null || category.getParentId() == 0L) {
                topCategories.add(category);
            } else {
                SysFileCategory parent = categoryMap.get(category.getParentId());
                if (parent != null) {
                    if (parent.getChildren() == null) {
                        parent.setChildren(new ArrayList<>());
                    }
                    parent.getChildren().add(category);
                }
            }
        }
        
        return topCategories;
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
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteCategory(List<Long> ids) {
        if (ObjectUtils.isEmpty(ids)) {
            return true;
        }
        
        List<SysFileCategory> categories = listByIds(ids);
        
        if (categories.size() != ids.size()) {
            throw new ServiceException(ApiResultEnum.ERROR_PARAM, "部分分类不存在");
        }
        
        List<Long> existIds = categories.stream()
                .map(SysFileCategory::getId)
                .collect(Collectors.toList());
        
        Map<Long, Long> fileCountMap = getFileCountMap(existIds);
        
        Map<Long, Long> childrenCountMap = getChildrenCountMap(existIds);
        
        for (SysFileCategory category : categories) {
            Long fileCount = fileCountMap.getOrDefault(category.getId(), 0L);
            if (fileCount > 0) {
                throw new ServiceException(ApiResultEnum.ERROR_PARAM, 
                        "分类【" + category.getName() + "】下存在" + fileCount + "个文件，无法删除");
            }
            
            Long childrenCount = childrenCountMap.getOrDefault(category.getId(), 0L);
            if (childrenCount > 0) {
                throw new ServiceException(ApiResultEnum.ERROR_PARAM, 
                        "分类【" + category.getName() + "】下存在" + childrenCount + "个子分类，无法删除");
            }
        }
        
        return removeByIds(ids);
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

    private Map<Long, Long> getFileCountMap(List<Long> categoryIds) {
        if (ObjectUtils.isEmpty(categoryIds)) {
            return Collections.emptyMap();
        }
        
        List<Map<String, Object>> results = baseMapper.countFilesByCategoryIds(categoryIds);
        if (ObjectUtils.isEmpty(results)) {
            return Collections.emptyMap();
        }
        
        Map<Long, Long> fileCountMap = new HashMap<>();
        for (Map<String, Object> result : results) {
            Object categoryIdObj = result.get("categoryId");
            Object fileCountObj = result.get("fileCount");
            
            if (categoryIdObj != null && fileCountObj != null) {
                Long categoryId = ((Number) categoryIdObj).longValue();
                Long fileCount = ((Number) fileCountObj).longValue();
                fileCountMap.put(categoryId, fileCount);
            }
        }
        
        return fileCountMap;
    }

    private Map<Long, Long> getChildrenCountMap(List<Long> parentIds) {
        if (ObjectUtils.isEmpty(parentIds)) {
            return Collections.emptyMap();
        }
        
        List<SysFileCategory> children = baseMapper.selectByParentIds(parentIds);
        if (ObjectUtils.isEmpty(children)) {
            return Collections.emptyMap();
        }
        
        Map<Long, Long> childrenCountMap = new HashMap<>();
        for (SysFileCategory child : children) {
            Long parentId = child.getParentId();
            childrenCountMap.put(parentId, childrenCountMap.getOrDefault(parentId, 0L) + 1);
        }
        
        return childrenCountMap;
    }
}
