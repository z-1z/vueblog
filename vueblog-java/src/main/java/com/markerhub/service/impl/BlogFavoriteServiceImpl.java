package com.markerhub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.markerhub.entity.BlogFavorite;
import com.markerhub.mapper.BlogFavoriteMapper;
import com.markerhub.service.BlogFavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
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
public class BlogFavoriteServiceImpl extends ServiceImpl<BlogFavoriteMapper, BlogFavorite> implements BlogFavoriteService {

    @Autowired
    BlogFavoriteMapper blogFavoriteMapper;

    @Override
    public BlogFavorite getByUserIdAndBlogId(Long userId, Long blogId) {
        return blogFavoriteMapper.selectByUserIdAndBlogId(userId, blogId);
    }

    @Override
    public List<BlogFavorite> getTopFavoritesByUserId(Long userId) {
        return blogFavoriteMapper.selectTopFavoritesByUserId(userId);
    }

    @Override
    public List<BlogFavorite> getFavoritesByUserId(Long userId) {
        return blogFavoriteMapper.selectFavoritesByUserId(userId);
    }

    @Override
    public void addFavorite(Long userId, Long blogId) {
        BlogFavorite favorite = new BlogFavorite();
        favorite.setUserId(userId);
        favorite.setBlogId(blogId);
        favorite.setIsTop(0);
        favorite.setCreated(LocalDateTime.now());
        this.save(favorite);
    }

    @Override
    public void removeFavorite(Long userId, Long blogId) {
        QueryWrapper<BlogFavorite> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId).eq("blog_id", blogId);
        this.remove(wrapper);
    }

    @Override
    public void setTop(Long userId, Long blogId) {
        // 先取消该用户的所有置顶
        QueryWrapper<BlogFavorite> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        BlogFavorite cancelTop = new BlogFavorite();
        cancelTop.setIsTop(0);
        this.update(cancelTop, wrapper);

        // 设置新的置顶
        BlogFavorite favorite = this.getByUserIdAndBlogId(userId, blogId);
        if (favorite != null) {
            favorite.setIsTop(1);
            favorite.setTopTime(LocalDateTime.now());
            this.updateById(favorite);
        }
    }

    @Override
    public void cancelTop(Long userId, Long blogId) {
        BlogFavorite favorite = this.getByUserIdAndBlogId(userId, blogId);
        if (favorite != null) {
            favorite.setIsTop(0);
            favorite.setTopTime(null);
            this.updateById(favorite);
        }
    }

}