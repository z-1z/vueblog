package com.markerhub.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.markerhub.entity.BlogFavorite;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author 关注公众号：MarkerHub
 * @since 2020-05-25
 */
public interface BlogFavoriteService extends IService<BlogFavorite> {

    BlogFavorite getByUserIdAndBlogId(Long userId, Long blogId);

    List<BlogFavorite> getTopFavoritesByUserId(Long userId);

    List<BlogFavorite> getFavoritesByUserId(Long userId);

    void addFavorite(Long userId, Long blogId);

    void removeFavorite(Long userId, Long blogId);

    void setTop(Long userId, Long blogId);

    void cancelTop(Long userId, Long blogId);

}