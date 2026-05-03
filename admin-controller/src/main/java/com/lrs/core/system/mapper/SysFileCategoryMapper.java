package com.lrs.core.system.mapper;

import com.lrs.core.system.entity.SysFileCategory;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 文件分类表 Mapper 接口
 * </p>
 *
 * @author rstyro
 * @since 2026-05-03
 */
public interface SysFileCategoryMapper extends BaseMapper<SysFileCategory> {

    /**
     * 统计分类下的文件数量
     * @param categoryId 分类ID
     * @return 文件数量
     */
    Long countFilesByCategoryId(@Param("categoryId") Long categoryId);

    /**
     * 根据父级ID查询子分类
     * @param parentId 父级ID
     * @return 子分类列表
     */
    List<SysFileCategory> selectByParentId(@Param("parentId") Long parentId);
}
