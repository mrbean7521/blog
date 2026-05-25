package com.suse.blog.service;

public interface LikeService {
    //点赞
    boolean like(Integer authorId, Integer articleId);
    //取消点赞
    boolean unlike(Integer authorId, Integer articleId);
    //是否点赞
    boolean isLiked(Integer authorId, Integer articleId);
}