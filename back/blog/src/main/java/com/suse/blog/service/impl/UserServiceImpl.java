package com.suse.blog.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.suse.blog.common.PageResult;
import com.suse.blog.common.PasswordUtil;
import com.suse.blog.dao.*;
import com.suse.blog.entity.User;
import com.suse.blog.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserDao userDao;
    @Autowired
    private ArticleDao articleDao;
    @Autowired
    private CommentDao commentDao;
    @Autowired
    private FollowDao followDao;
    @Autowired
    private LikeDao likeDao;
    @Autowired
    private NotifyDao notifyDao;

    //登录
    @Override
    public User login(String username, String password) {
        User user = userDao.selectByUsername(username);
        if (user == null) {
            return null;
        }
        String storedPassword = user.getPassword();
        if (PasswordUtil.matches(password, storedPassword)) {
            return user;
        }
        if (password.equals(storedPassword)) {
            String encodedPassword = PasswordUtil.encode(password);
            userDao.updatePassword(user.getId(), encodedPassword);
            user.setPassword(encodedPassword);
            return user;
        }
        return null;
    }

    //注册
    @Override
    public boolean register(User user) {
        // 1. 检查用户名是否已存在
        if (userDao.countByUsername(user.getUsername()) > 0) {
            return false;
        }
        // 2. 处理邮箱默认值
        if (user.getEmail() == null || user.getEmail().isEmpty()) {
            user.setEmail(user.getUsername() + "@blog.com");
        } else {
            // 如果用户填写了邮箱，检查是否已被使用
            if (userDao.countByEmail(user.getEmail()) > 0) {
                return false;
            }
        }
        // 3. 加密密码
        String encodedPassword = PasswordUtil.encode(user.getPassword());
        user.setPassword(encodedPassword);

        // 4. 设置默认值
        user.setRegtime(new Date());
        user.setAuthorname(user.getUsername());   // 昵称默认与用户名相同
        user.setAvatar("/avatar/default_avatar.jpg");
        user.setBrief("该用户很神秘，什么也没留下");
        user.setSex(0);   // 默认未知
        user.setStatus(1);
        user.setPermission(0);
        user.setArticleCount(0);
        user.setFollowCount(0);
        user.setFansCount(0);

        // 5. 插入数据库
        int rows = userDao.insertUser(user);
        return rows > 0;
    }


    @Override
    public List<User> findAllUsers(String keyword) {
        return userDao.selectAll(keyword);
    }

    @Override
    public User findById(Integer id) {
        return userDao.selectById(id);
    }

    @Override
    public boolean updateUser(User user) {
        return userDao.updateUser(user) > 0;
    }

    @Override
    @Transactional
    public boolean deleteUser(Integer id) {
        // 1. 获取该用户的所有文章ID
        List<Integer> articleIds = articleDao.selectIdsByAuthorId(id);
        if (articleIds != null && !articleIds.isEmpty()) {
            // 2. 删除这些文章下的所有评论
            commentDao.batchDeleteByArticleIds(articleIds);
            // 3. 删除这些文章
            articleDao.batchDeleteArticles(articleIds);
        }
        // 4. 删除该用户发表的所有评论（未被文章级联删除的独立评论）
        commentDao.deleteByAuthorId(id);
        // 5. 删除关注关系（关注和被关注）
        followDao.deleteByAuthorId(id);
        // 6. 删除点赞记录
        likeDao.deleteByAuthorId(id);
        // 7. 删除通知
        notifyDao.deleteNotify(id);
        // 8. 最后删除用户本身
        int rows = userDao.deleteUser(id);
        return rows > 0;
    }

    @Override
    public boolean updateAvatar(Integer authorId, String avatarPath) {
        return userDao.updateAvatar(authorId, avatarPath) > 0;
    }

    @Override
    public boolean updateUserStatus(Integer authorId, Integer status) {
        return userDao.updateUserStatus(authorId, status) > 0;
    }

    @Override
    public PageResult<User> findUsersByPage(String keyword, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<User> list = userDao.selectAll(keyword);
        PageInfo<User> pageInfo = new PageInfo<>(list);
        PageResult<User> result = new PageResult<>();
        result.setTotal(pageInfo.getTotal());
        result.setRows(pageInfo.getList());
        return result;
    }

    @Override
    public void increaseArticleCount(Integer authorId, int increment) {
        userDao.increaseArticleCount(authorId, increment);
    }

    @Override
    public void decreaseArticleCount(Integer authorId, int decrement) {
        userDao.decreaseArticleCount(authorId, decrement);
    }
}
