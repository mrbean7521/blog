package com.suse.blog.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.suse.blog.common.PageResult;
import com.suse.blog.dao.ArticleDao;
import com.suse.blog.dao.CommentDao;
import com.suse.blog.entity.Article;
import com.suse.blog.entity.Comment;
import com.suse.blog.entity.User;
import com.suse.blog.service.CommentService;
import com.suse.blog.service.NotifyService;
import com.suse.blog.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentDao commentDao;
    @Autowired
    private ArticleDao articleDao;
    @Autowired
    private UserService userService;
    @Autowired
    private NotifyService notifyService;


    @Override
    public List<Comment> getCommentsByArticle(Integer articleId) {
        return commentDao.selectByArticleId(articleId);
    }

    @Override
    @Transactional
    public boolean addComment(Comment comment) {
        // 插入评论
        int rows = commentDao.insertComment(comment);
        if (rows == 0) return false;

        // 发送通知
        Article article = articleDao.selectById(comment.getArticleId());
        if (article == null) return true;

        // 如果是回复评论，则通知被回复者；否则通知文章作者
        Integer targetAuthorId = null;
        if (comment.getParentId() != null && comment.getParentId() > 0) {
            Comment parent = commentDao.selectById(comment.getParentId());
            if (parent != null) {
                targetAuthorId = parent.getAuthorId();
            }
        } else {
            targetAuthorId = article.getAuthorId();
        }

        // 不给自己发通知
        if (targetAuthorId != null && !targetAuthorId.equals(comment.getAuthorId())) {
            User commenter = userService.findById(comment.getAuthorId());
            String content = commenter.getAuthorname() + " 评论了您的文章《" + article.getTitle() + "》";
            if (comment.getParentId() != null) {
                content = commenter.getAuthorname() + " 回复了您的评论";
            }
            notifyService.sendNotify(targetAuthorId, "comment", content, article.getId());
        }
        return true;
    }

    @Override
    public boolean deleteComment(Integer commentId) {
        Comment comment = commentDao.selectById(commentId);
        if (comment == null) return false;
        int rows = commentDao.deleteComment(commentId);
        if (rows > 0) {
            notifyService.sendNotify(comment.getAuthorId(), "comment",
                    "您的评论已被管理员删除。");
        }
        return rows > 0;
    }


    @Override
    public List<Comment> getAllComments(Integer status) {
        return commentDao.selectAllComments(status);
    }

    @Override
    public boolean auditComment(Integer commentId, Integer status) {
        if (status == 0) {
            return deleteComment(commentId);
        } else if (status == 1) {
            int rows = commentDao.updateCommentStatus(commentId, status);
            return rows > 0;
        }
        return false;
    }

    @Override
    public PageResult<Comment> findByCondition(Integer status, String articleTitle, String authorName, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Comment> list = commentDao.selectByCondition(status, articleTitle, authorName);
        PageInfo<Comment> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    @Transactional
    public boolean batchDeleteComments(List<Integer> ids) {
        // 先查询评论信息（含作者ID）
        List<Comment> comments = commentDao.selectByIds(ids);
        if (comments.isEmpty()) return false;
        int rows = commentDao.batchDeleteComments(ids);
        if (rows > 0) {
            for (Comment comment : comments) {
                notifyService.sendNotify(comment.getAuthorId(), "comment",
                        "您的评论《" + comment.getContent() + "》因违规已被管理员删除。");
            }
        }
        return rows > 0;
    }
}