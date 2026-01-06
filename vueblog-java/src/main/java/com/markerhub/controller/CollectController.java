package com.markerhub.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.markerhub.common.lang.Result;
import com.markerhub.entity.Blog;
import com.markerhub.entity.Collect;
import com.markerhub.service.BlogService;
import com.markerhub.service.CollectService;
import com.markerhub.util.ShiroUtil;
import org.apache.shiro.authz.annotation.RequiresAuthentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 收藏控制器
 * </p>
 *
 * @author markerhub
 * @since 2024-01-07
 */
@RestController
public class CollectController {

    @Autowired
    CollectService collectService;

    @Autowired
    BlogService blogService;

    /**
     * 收藏/取消收藏博客
     */
    @RequiresAuthentication
    @PostMapping("/collect/{blogId}")
    public Result collect(@PathVariable Long blogId) {
        Long userId = ShiroUtil.getProfile().getId();

        QueryWrapper<Collect> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("blog_id", blogId);
        Collect collect = collectService.getOne(queryWrapper);

        if (collect != null) {
            // 已收藏，取消收藏
            collectService.removeById(collect.getId());
            return Result.succ("取消收藏成功");
        } else {
            // 未收藏，添加收藏
            collect = new Collect();
            collect.setUserId(userId);
            collect.setBlogId(blogId);
            collect.setIsTop(0);
            collect.setCreated(LocalDateTime.now());
            collectService.save(collect);
            return Result.succ("收藏成功");
        }
    }

    /**
     * 获取用户收藏的博客列表
     */
    @RequiresAuthentication
    @GetMapping("/collects")
    public Result getCollects(@RequestParam(defaultValue = "1") Integer currentPage) {
        Long userId = ShiroUtil.getProfile().getId();

        // 查询用户收藏的博客ID列表
        QueryWrapper<Collect> collectWrapper = new QueryWrapper<>();
        collectWrapper.eq("user_id", userId).orderByDesc("is_top").orderByDesc("created");
        List<Collect> collects = collectService.list(collectWrapper);

        // 提取博客ID
        List<Long> blogIds = collects.stream().map(Collect::getBlogId).collect(java.util.stream.Collectors.toList());
        if (blogIds.isEmpty()) {
            return Result.succ(new Page<>());
        }

        // 查询博客信息
        Page<Blog> page = new Page<>(currentPage, 5);
        QueryWrapper<Blog> blogWrapper = new QueryWrapper<>();
        blogWrapper.in("id", blogIds).orderByDesc("created");
        IPage<Blog> pageData = blogService.page(page, blogWrapper);

        return Result.succ(pageData);
    }

    /**
     * 设置收藏博客为置顶
     */
    @RequiresAuthentication
    @PostMapping("/collect/top/{blogId}")
    public Result setTop(@PathVariable Long blogId) {
        Long userId = ShiroUtil.getProfile().getId();

        // 先取消所有置顶
        QueryWrapper<Collect> updateWrapper = new QueryWrapper<>();
        updateWrapper.eq("user_id", userId).eq("is_top", 1);
        collectService.update(new Collect().setIsTop(0), updateWrapper);

        // 设置当前博客为置顶
        QueryWrapper<Collect> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("blog_id", blogId);
        Collect collect = collectService.getOne(queryWrapper);
        if (collect != null) {
            collect.setIsTop(1);
            collectService.updateById(collect);
        }

        return Result.succ("置顶成功");
    }

    /**
     * 获取用户置顶的博客
     */
    @RequiresAuthentication
    @GetMapping("/collect/top")
    public Result getTopCollect() {
        Long userId = ShiroUtil.getProfile().getId();

        QueryWrapper<Collect> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("is_top", 1);
        Collect collect = collectService.getOne(queryWrapper);

        if (collect != null) {
            Blog blog = blogService.getById(collect.getBlogId());
            return Result.succ(blog);
        }

        return Result.succ(null);
    }

    /**
     * 检查博客是否已收藏
     */
    @RequiresAuthentication
    @GetMapping("/collect/check/{blogId}")
    public Result checkCollect(@PathVariable Long blogId) {
        Long userId = ShiroUtil.getProfile().getId();

        QueryWrapper<Collect> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("blog_id", blogId);
        Collect collect = collectService.getOne(queryWrapper);

        return Result.succ(collect != null);
    }
}
