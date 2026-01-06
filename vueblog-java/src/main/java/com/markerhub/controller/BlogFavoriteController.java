package com.markerhub.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.markerhub.common.lang.Result;
import com.markerhub.entity.Blog;
import com.markerhub.entity.BlogFavorite;
import com.markerhub.service.BlogFavoriteService;
import com.markerhub.service.BlogService;
import com.markerhub.util.ShiroUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author 关注公众号：MarkerHub
 * @since 2020-05-25
 */
@RestController
public class BlogFavoriteController {

    @Autowired
    BlogFavoriteService blogFavoriteService;

    @Autowired
    BlogService blogService;

    @GetMapping("/favorites")
    public Result getFavorites() {
        Long userId = ShiroUtil.getProfile().getId();
        List<BlogFavorite> favorites = blogFavoriteService.getFavoritesByUserId(userId);
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (BlogFavorite favorite : favorites) {
            Blog blog = blogService.getById(favorite.getBlogId());
            if (blog != null) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", favorite.getId());
                item.put("blogId", blog.getId());
                item.put("title", blog.getTitle());
                item.put("description", blog.getDescription());
                item.put("created", blog.getCreated());
                item.put("isTop", favorite.getIsTop());
                result.add(item);
            }
        }
        
        return Result.succ(result);
    }

    @GetMapping("/favorite/{blogId}")
    public Result isFavorite(@PathVariable Long blogId) {
        Long userId = ShiroUtil.getProfile().getId();
        BlogFavorite favorite = blogFavoriteService.getByUserIdAndBlogId(userId, blogId);
        return Result.succ(favorite != null);
    }

    @PostMapping("/favorite/{blogId}")
    public Result addFavorite(@PathVariable Long blogId) {
        Long userId = ShiroUtil.getProfile().getId();
        BlogFavorite favorite = blogFavoriteService.getByUserIdAndBlogId(userId, blogId);
        if (favorite == null) {
            blogFavoriteService.addFavorite(userId, blogId);
        }
        return Result.succ(null);
    }

    @DeleteMapping("/favorite/{blogId}")
    public Result removeFavorite(@PathVariable Long blogId) {
        Long userId = ShiroUtil.getProfile().getId();
        blogFavoriteService.removeFavorite(userId, blogId);
        return Result.succ(null);
    }

    @PostMapping("/favorite/top/{blogId}")
    public Result setTop(@PathVariable Long blogId) {
        Long userId = ShiroUtil.getProfile().getId();
        blogFavoriteService.setTop(userId, blogId);
        return Result.succ(null);
    }

    @DeleteMapping("/favorite/top/{blogId}")
    public Result cancelTop(@PathVariable Long blogId) {
        Long userId = ShiroUtil.getProfile().getId();
        blogFavoriteService.cancelTop(userId, blogId);
        return Result.succ(null);
    }

}