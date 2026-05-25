package com.suse.blog.entity;

import java.util.Date;

public class Follow {
    private Integer id;
    private Integer followId;     // 关注者ID
    private Integer followedId;   // 被关注者ID
    private Date foltime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getFollowId() {
        return followId;
    }

    public void setFollowId(Integer followId) {
        this.followId = followId;
    }

    public Integer getFollowedId() {
        return followedId;
    }

    public void setFollowedId(Integer followedId) {
        this.followedId = followedId;
    }

    public Date getFoltime() {
        return foltime;
    }

    public void setFoltime(Date foltime) {
        this.foltime = foltime;
    }
}
