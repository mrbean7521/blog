package com.suse.blog.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.suse.blog.common.PageResult;
import com.suse.blog.dao.ArticleDao;
import com.suse.blog.entity.Article;
import com.suse.blog.entity.User;
import com.suse.blog.service.ArticleService;
import com.suse.blog.service.NotifyService;
import com.suse.blog.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ArticleServiceImpl implements ArticleService {

    @Autowired
    private ArticleDao articleDao;
    @Autowired
    private NotifyService notifyService;
    @Autowired
    private UserService userService;

    @Override
    public Article findById(Integer id) {
        return articleDao.selectById(id);
    }

    @Override
    public List<Article> findAll(String title, String type, Integer status) {
        return articleDao.selectAll(title, type, status);
    }

    @Override
    public List<Article> findByStatus(Integer status) {
        return articleDao.selectByStatus(status);
    }

    @Override
    public List<Article> findByAuthorId(Integer authorId) {
        return articleDao.selectByAuthorId(authorId);
    }

    @Override
    @Transactional
    public boolean addArticle(Article article) {
        article.setStatus(0);
        article.setLikeCount(0);
        int rows = articleDao.insertArticle(article);
        if (rows > 0) {
            userService.increaseArticleCount(article.getAuthorId(), 1);
            // 获取作者昵称
            User author = userService.findById(article.getAuthorId());
            String authorName = author != null ? author.getAuthorname() : "用户" + article.getAuthorId();
            // 发送通知给所有管理员（带文章ID）
            notifyService.sendNotifyToAdmin("audit",
                    authorName + " 发布了新文章《" + article.getTitle() + "》，请审核。",
                    article.getId());
        }
        return rows > 0;
    }

    @Override
    public boolean updateArticle(Article article) {
        return articleDao.updateArticle(article) > 0;
    }

    @Override
    @Transactional
    public boolean auditArticle(Integer id, Integer status) {
        Article article = articleDao.selectById(id);
        if (article == null) return false;
        article.setStatus(status);
        boolean updated = articleDao.updateArticle(article) > 0;
        if (updated && (status == 1 || status == 2)) {
            String content = status == 1 ? "您的文章《" + article.getTitle() + "》已通过审核" :
                    "您的文章《" + article.getTitle() + "》未通过审核，请修改后重新提交";
            // 传入文章ID
            notifyService.sendNotify(article.getAuthorId(), "audit", content, article.getId());
        }
        return updated;
    }

    @Override
    @Transactional
    public boolean deleteArticle(Integer id) {
        Article article = articleDao.selectById(id);
        if (article == null) return false;
        int rows = articleDao.deleteArticle(id);
        if (rows > 0) {
            userService.decreaseArticleCount(article.getAuthorId(), 1);
        }
        return rows > 0;
    }

    @Override
    public PageResult<Article> findByCondition(String title, String type, Integer status, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Article> list = articleDao.selectAll(title, type, status);
        PageInfo<Article> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    //批量删除
    @Override
    @Transactional
    public boolean batchDeleteArticles(List<Integer> ids) {
        // 1. 查询要删除的文章（包含作者ID和标题）
        List<Article> articles = articleDao.selectByIds(ids);
        if (articles.isEmpty()) return false;

        // 2. 批量删除文章
        int rows = articleDao.batchDeleteArticles(ids);
        if (rows > 0) {
            // 3. 统计每个作者被删除的文章数量
            Map<Integer, Integer> authorCountMap = new HashMap<>();
            for (Article article : articles) {
                authorCountMap.put(article.getAuthorId(), authorCountMap.getOrDefault(article.getAuthorId(), 0) + 1);
            }
            // 4. 更新每个作者的 articleCount
            for (Map.Entry<Integer, Integer> entry : authorCountMap.entrySet()) {
                userService.decreaseArticleCount(entry.getKey(), entry.getValue());
            }
            // 5. 发送通知
            for (Article article : articles) {
                notifyService.sendNotify(article.getAuthorId(), "article",
                        "您的文章《" + article.getTitle() + "》已被管理员删除。");
            }
        }
        return rows > 0;
    }

    @Override
    public PageResult<Article> findPublished(String title, String type, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Article> list = articleDao.selectAll(title, type, 1); // status=1 已发布
        PageInfo<Article> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }
}