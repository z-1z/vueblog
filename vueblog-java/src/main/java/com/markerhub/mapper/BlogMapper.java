package com.markerhub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.markerhub.common.dto.BlogDto;
import com.markerhub.entity.Blog;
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
public interface BlogMapper extends BaseMapper<Blog> {

    List<BlogDto> selectBlogsWithFavoriteInfo(@Param("userId") Long userId, @Param("offset") Integer offset, @Param("limit") Integer limit);

    Integer countBlogsWithFavoriteInfo(@Param("userId") Long userId);

}