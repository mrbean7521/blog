package com.suse.blog.service;

import com.suse.blog.common.PageResult;
import com.suse.blog.entity.User;

import java.util.List;

public interface UserService {
    // 登录
    User login(String username, String password);

    // 注册
    boolean register(User user);

    // 查询所有用户（支持关键词）
    List<User> findAllUsers(String keyword);
    // 根据ID查询用户
    User findById(Integer id);
    // 更新用户信息
    boolean updateUser(User user);
    // 删除用户
    boolean deleteUser(Integer id);

    //更新用户头像
    boolean updateAvatar(Integer authorId, String avatarPath);

    //更新用户账号状态
    boolean updateUserStatus(Integer authorId, Integer status);

    //分页查询
    PageResult<User> findUsersByPage(String keyword, Integer pageNum, Integer pageSize);

    void increaseArticleCount(Integer authorId, int increment);

    void decreaseArticleCount(Integer authorId, int decrement);
}
