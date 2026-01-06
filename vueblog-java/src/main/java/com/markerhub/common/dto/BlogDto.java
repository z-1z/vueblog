package com.markerhub.common.dto;

import com.markerhub.entity.Blog;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BlogDto extends Blog {
    
    private Boolean isFavorite;
    private Boolean isTop;
    private LocalDateTime topTime;
    
}