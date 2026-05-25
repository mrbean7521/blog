package com.suse.blog.service;

import com.suse.blog.common.PageResult;
import com.suse.blog.entity.Article;

import java.util.List;

public interface ArticleService {
    // 根据ID查询
    Article findById(Integer id);

    // 条件查询（标题、类型）
    List<Article> findAll(String title, String type, Integer status);

    // 根据状态查询
    List<Article> findByStatus(Integer status);

    // 根据作者ID查询
    List<Article> findByAuthorId(Integer authorId);

    // 发布文章（状态为0审核中）
    boolean addArticle(Article article);

    // 更新文章（管理员或作者本人）
    boolean updateArticle(Article article);

    // 审核文章（通过/拒绝）
    boolean auditArticle(Integer id, Integer status);

    // 删除文章
    boolean deleteArticle(Integer id);

    PageResult<Article> findByCondition(String title, String type, Integer status, Integer pageNum, Integer pageSize);

    //批量删除
    boolean batchDeleteArticles(List<Integer> ids);

    //首页分页显示文章
    PageResult<Article> findPublished(String title, String type, Integer pageNum, Integer pageSize);

}
