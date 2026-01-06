package com.markerhub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.markerhub.entity.BlogFavorite;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author 关注公众号：MarkerHub
 * @since 2020-05-25
 */
public interface BlogFavoriteMapper extends BaseMapper<BlogFavorite> {

    BlogFavorite selectByUserIdAndBlogId(@Param("userId") Long userId, @Param("blogId") Long blogId);

    List<BlogFavorite> selectTopFavoritesByUserId(@Param("userId") Long userId);

    List<BlogFavorite> selectFavoritesByUserId(@Param("userId") Long userId);

}