package com.suse.blog.service.impl;

import com.suse.blog.dao.ArticleDao;
import com.suse.blog.dao.LikeDao;
import com.suse.blog.dao.NotifyDao;
import com.suse.blog.dao.UserDao;
import com.suse.blog.entity.Article;
import com.suse.blog.entity.Notify;
import com.suse.blog.entity.User;
import com.suse.blog.service.LikeService;
import com.suse.blog.service.NotifyService;
import com.suse.blog.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;

@Service
public class LikeServiceImpl implements LikeService {

    @Autowired
    private LikeDao likeDao;
    @Autowired
    private ArticleDao articleDao;
    @Autowired
    private NotifyService notifyService;
    @Autowired
    private UserService userService;

    @Override
    @Transactional
    public boolean like(Integer authorId, Integer articleId) {
        if (likeDao.existsLike(authorId, articleId) > 0) {
            return false; // 已经点过赞
        }
        // 插入点赞记录
        likeDao.insertLike(authorId, articleId);
        // 文章点赞数+1
        articleDao.updateLikeCount(articleId, 1);

        // 发送点赞通知（不给自己发）
        Article article = articleDao.selectById(articleId);
        if (article != null && !article.getAuthorId().equals(authorId)) {
            User user = userService.findById(authorId);
            String content = user.getAuthorname() + " 点赞了您的文章《" + article.getTitle() + "》";
            // 使用通知服务，传入文章ID
            notifyService.sendNotify(article.getAuthorId(), "like", content, articleId);
        }
        return true;
    }

    @Override
    @Transactional
    public boolean unlike(Integer authorId, Integer articleId) {
        if (likeDao.existsLike(authorId, articleId) == 0) {
            return false; // 未点过赞
        }
        likeDao.deleteLike(authorId, articleId);
        articleDao.updateLikeCount(articleId, -1);
        return true;
    }

    @Override
    public boolean isLiked(Integer authorId, Integer articleId) {
        return likeDao.existsLike(authorId, articleId) > 0;
    }
}