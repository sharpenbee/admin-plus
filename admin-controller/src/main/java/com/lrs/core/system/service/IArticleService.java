package com.lrs.core.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lrs.core.system.dto.BaseDto;
import com.lrs.core.system.entity.Article;

import java.util.List;

public interface IArticleService extends IService<Article> {

    Page<Article> getPage(Page page, BaseDto dto);
    boolean add(Article item);
    boolean edit(Article item);
    boolean del(Long id);
    boolean batchDel(List<Long> ids);

}
