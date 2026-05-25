package com.suse.blog.entity;

import java.util.Date;

public class Like {
    private Integer id;
    private Integer authorId;   // 点赞用户ID
    private Integer articleId;  // 文章ID
    private Date liketime;      // 点赞时间


    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Integer authorId) {
        this.authorId = authorId;
    }

    public Integer getArticleId() {
        return articleId;
    }

    public void setArticleId(Integer articleId) {
        this.articleId = articleId;
    }

    public Date getLiketime() {
        return liketime;
    }

    public void setLiketime(Date liketime) {
        this.liketime = liketime;
    }
}
