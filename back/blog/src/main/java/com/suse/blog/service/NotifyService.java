package com.suse.blog.service;

import com.suse.blog.common.PageResult;
import com.suse.blog.entity.Notify;
import java.util.List;

public interface NotifyService {
    // 获取用户所有通知
    List<Notify> getUserNotifies(Integer authorId);

    // 分页获取用户通知
    PageResult<Notify> getUserNotifiesByPage(Integer authorId, Integer pageNum, Integer pageSize);

    // 获取未读通知数量
    int getUnreadCount(Integer authorId);

    // 标记单条通知为已读
    boolean markAsRead(Integer notifyId);

    // 发送通知（普通）
    void sendNotify(Integer authorId, String type, String content);

    // 发送通知（带文章ID，用于评论跳转）
    void sendNotify(Integer authorId, String type, String content, Integer articleId);

    // 发送通知给所有管理员
    void sendNotifyToAdmin(String type, String content);

    // 发送通知给所有管理员（带文章ID）
    void sendNotifyToAdmin(String type, String content, Integer articleId);

    // 删除单条通知
    boolean deleteNotify(Integer notifyId);

    // 清空用户所有通知
    boolean clearNotifies(Integer authorId);
}