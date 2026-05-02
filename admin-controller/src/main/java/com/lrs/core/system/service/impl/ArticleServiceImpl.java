package com.lrs.core.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lrs.core.system.dto.BaseDto;
import com.lrs.core.system.entity.Article;
import com.lrs.core.system.mapper.ArticleMapper;
import com.lrs.core.system.service.IArticleService;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.List;

@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements IArticleService {

    @Override
    public Page<Article> getPage(Page page, BaseDto dto) {
        LambdaQueryWrapper<Article> queryWrapper = new LambdaQueryWrapper<>();
        if (!ObjectUtils.isEmpty(dto.getKeyword())) {
            queryWrapper.like(Article::getTitle, dto.getKeyword())
                    .or().like(Article::getAuthor, dto.getKeyword());
        }
        queryWrapper.orderByDesc(Article::getCreateTime);
        return page(page, queryWrapper);
    }

    @Override
    public boolean add(Article item) {
        return save(item);
    }

    @Override
    public boolean edit(Article item) {
        return updateById(item);
    }

    @Override
    public boolean del(Long id) {
        return removeById(id);
    }

    @Override
    public boolean batchDel(List<Long> ids) {
        return removeBatchByIds(ids);
    }

}
