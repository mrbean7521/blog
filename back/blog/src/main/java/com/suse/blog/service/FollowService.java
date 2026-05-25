package com.suse.blog.service;

import java.util.List;

public interface FollowService {
    //关注
    boolean follow(Integer followId, Integer followedId);
    //取消关注
    boolean unfollow(Integer followId, Integer followedId);
    //已经关注
    boolean isFollowing(Integer followId, Integer followedId);
    //获取关注列表
    List<Integer> getFollowIds(Integer followId);
    //获取粉丝列表
    List<Integer> getFollowerIds(Integer followedId);
    //获取关注数
    int getFollowCount(Integer followId);
    //获取粉丝数
    int getFollowerCount(Integer followedId);
}