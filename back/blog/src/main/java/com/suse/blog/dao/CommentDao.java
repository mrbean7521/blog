package com.suse.blog.dao;

import com.suse.blog.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface CommentDao {
    // 根据文章ID查询所有正常评论（status=1）
    List<Comment> selectByArticleId(@Param("articleId") Integer articleId);

    // 插入评论
    int insertComment(Comment comment);

    // 软删除评论（将status设为0）
    int deleteComment(@Param("id") Integer id);

    // 根据ID查询评论（用于回复时获取文章作者等）
    Comment selectById(@Param("id") Integer id);

    // 查询所有评论（管理员用，可选状态筛选，并关联用户和文章表）
    List<Comment> selectAllComments(@Param("status") Integer status);

    // 更新评论状态（审核）
    int updateCommentStatus(@Param("id") Integer id, @Param("status") Integer status);

    //根据状态、标题、作者名筛选
    List<Comment> selectByCondition(@Param("status") Integer status,
                                    @Param("articleTitle") String articleTitle,
                                    @Param("authorName") String authorName);

    // 批量删除评论
    int batchDeleteComments(@Param("ids") List<Integer> ids);

    // 根据ID列表查询评论（用于发送通知）
    List<Comment> selectByIds(@Param("ids") List<Integer> ids);

    // 根据文章ID列表批量删除评论（物理删除）
    int batchDeleteByArticleIds(@Param("articleIds") List<Integer> articleIds);

    // 根据作者ID删除所有评论（物理删除）
    int deleteByAuthorId(@Param("authorId") Integer authorId);
}