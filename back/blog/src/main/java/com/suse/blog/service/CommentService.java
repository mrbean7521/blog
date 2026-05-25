package com.suse.blog.service;

import com.suse.blog.common.PageResult;
import com.suse.blog.entity.Comment;
import java.util.List;

public interface CommentService {
    //获取全部评论
    List<Comment> getCommentsByArticle(Integer articleId);
    //新增评论
    boolean addComment(Comment comment);
    //删除评论
    boolean deleteComment(Integer commentId);
    //获取全部评论
    List<Comment> getAllComments(Integer status);
    //编辑评论
    boolean auditComment(Integer commentId, Integer status);
    //分页获取评论
    PageResult<Comment> findByCondition(Integer status, String articleTitle, String authorName, Integer pageNum, Integer pageSize);
    //批量删除评论
    boolean batchDeleteComments(List<Integer> ids);
}