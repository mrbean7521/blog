package com.suse.blog.service.impl;

import com.suse.blog.dao.FollowDao;
import com.suse.blog.dao.UserDao;
import com.suse.blog.entity.User;
import com.suse.blog.service.FollowService;
import com.suse.blog.service.NotifyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class FollowServiceImpl implements FollowService {

    @Autowired
    private FollowDao followDao;
    @Autowired
    private UserDao userDao;
    @Autowired
    private NotifyService notifyService;

    @Override
    @Transactional
    public boolean follow(Integer followId, Integer followedId) {
        // 不能关注自己
        if (followId.equals(followedId)) return false;
        // 已经关注过
        if (followDao.existsFollow(followId, followedId) > 0) return false;
        // 插入关注记录
        int rows = followDao.insertFollow(followId, followedId);
        if (rows > 0) {
            // 更新被关注者的粉丝数
            User followed = userDao.selectById(followedId);
            if (followed != null) {
                if (followed.getFansCount() == null) followed.setFansCount(0);
                followed.setFansCount(followed.getFansCount() + 1);
                userDao.updateUser(followed);
            }
            // 更新关注者的关注数
            User follower = userDao.selectById(followId);
            if (follower != null) {
                if (follower.getFollowCount() == null) follower.setFollowCount(0);
                follower.setFollowCount(follower.getFollowCount() + 1);
                userDao.updateUser(follower);
            }
            // 发送通知
            notifyService.sendNotify(followedId, "follow",
                    follower.getAuthorname() + " 关注了您");
        }
        return rows > 0;
    }

    @Override
    @Transactional
    public boolean unfollow(Integer followId, Integer followedId) {
        if (followDao.existsFollow(followId, followedId) == 0) return false;
        int rows = followDao.deleteFollow(followId, followedId);
        if (rows > 0) {
            User followed = userDao.selectById(followedId);
            if (followed != null && followed.getFansCount() != null && followed.getFansCount() > 0) {
                followed.setFansCount(followed.getFansCount() - 1);
                userDao.updateUser(followed);
            }
            User follower = userDao.selectById(followId);
            if (follower != null && follower.getFollowCount() != null && follower.getFollowCount() > 0) {
                follower.setFollowCount(follower.getFollowCount() - 1);
                userDao.updateUser(follower);
            }
            notifyService.sendNotify(followedId, "unfollow",
                    follower.getAuthorname() + " 取消了对您的关注");
        }
        return rows > 0;
    }

    @Override
    public boolean isFollowing(Integer followId, Integer followedId) {
        return followDao.existsFollow(followId, followedId) > 0;
    }

    @Override
    public List<Integer> getFollowIds(Integer followId) {
        return followDao.selectFollowIds(followId);
    }

    @Override
    public List<Integer> getFollowerIds(Integer followedId) {
        return followDao.selectFollowerIds(followedId);
    }

    @Override
    public int getFollowCount(Integer followId) {
        return followDao.countFollow(followId);
    }

    @Override
    public int getFollowerCount(Integer followedId) {
        return followDao.countFollower(followedId);
    }
}