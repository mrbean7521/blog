package com.suse.blog.dao;

import com.suse.blog.entity.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ArticleDao {
    // 根据ID查询
    Article selectById(@Param("id") Integer id);

    // 查询所有文章（支持标题模糊搜索、类型、状态筛选）
    List<Article> selectAll(@Param("title") String title,
                            @Param("type") String type,
                            @Param("status") Integer status);

    // 根据状态查询文章（审核中、已通过、已拒绝）
    List<Article> selectByStatus(@Param("status") Integer status);

    // 根据作者ID查询文章
    List<Article> selectByAuthorId(@Param("authorId") Integer authorId);

    // 插入文章
    int insertArticle(Article article);

    // 更新文章（标题、简介、内容、类型、状态）
    int updateArticle(Article article);

    // 更新点赞数（增量）
    int updateLikeCount(@Param("id") Integer id, @Param("inc") int inc);

    // 删除文章（物理删除）
    int deleteArticle(@Param("id") Integer id);

    // 批量删除文章（根据ID列表）
    int batchDeleteArticles(@Param("ids") List<Integer> ids);

    // 根据ID列表查询文章（用于发送通知）
    List<Article> selectByIds(@Param("ids") List<Integer> ids);

    // 根据作者ID获取所有文章ID
    List<Integer> selectIdsByAuthorId(@Param("authorId") Integer authorId);
}
