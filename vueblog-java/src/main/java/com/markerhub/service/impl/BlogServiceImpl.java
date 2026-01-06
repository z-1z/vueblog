package com.markerhub.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.markerhub.common.dto.BlogDto;
import com.markerhub.entity.Blog;
import com.markerhub.mapper.BlogMapper;
import com.markerhub.service.BlogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 关注公众号：MarkerHub
 * @since 2020-05-25
 */
@Service
public class BlogServiceImpl extends ServiceImpl<BlogMapper, Blog> implements BlogService {

    @Autowired
    BlogMapper blogMapper;

    @Override
    public IPage<BlogDto> getBlogsWithFavoriteInfo(Page page, Long userId) {
        Integer offset = (int)(page.getCurrent() - 1) * (int)page.getSize();
        Integer limit = (int)page.getSize();
        
        List<BlogDto> records = blogMapper.selectBlogsWithFavoriteInfo(userId, offset, limit);
        Integer total = blogMapper.countBlogsWithFavoriteInfo(userId);
        
        page.setRecords(records);
        page.setTotal(total);
        
        return page;
    }

}
