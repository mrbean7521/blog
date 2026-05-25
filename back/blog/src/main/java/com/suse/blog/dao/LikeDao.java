package com.suse.blog.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
@Mapper
public interface LikeDao {
    // 检查是否已点赞
    int existsLike(@Param("authorId") Integer authorId, @Param("articleId") Integer articleId);

    // 新增点赞记录
    int insertLike(@Param("authorId") Integer authorId, @Param("articleId") Integer articleId);

    // 删除点赞记录
    int deleteLike(@Param("authorId") Integer authorId, @Param("articleId") Integer articleId);

    // 删除某用户的所有点赞记录
    int deleteByAuthorId(@Param("authorId") Integer authorId);
}
