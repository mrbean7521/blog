package com.suse.blog.service.impl;

import com.suse.blog.common.PageResult;
import com.suse.blog.dao.NotifyDao;
import com.suse.blog.dao.UserDao;
import com.suse.blog.entity.Notify;
import com.suse.blog.service.NotifyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.List;

@Service
public class NotifyServiceImpl implements NotifyService {

    @Autowired
    private NotifyDao notifyDao;
    @Autowired
    private UserDao userDao;

    @Override
    public List<Notify> getUserNotifies(Integer authorId) {
        return notifyDao.selectByAuthorId(authorId);
    }

    @Override
    public PageResult<Notify> getUserNotifiesByPage(Integer authorId, Integer pageNum, Integer pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Notify> list = notifyDao.selectByAuthorIdPage(authorId, offset, pageSize);
        int total = notifyDao.countByAuthorId(authorId);
        return new PageResult<>(total, list);
    }

    @Override
    public int getUnreadCount(Integer authorId) {
        return notifyDao.countUnread(authorId);
    }

    @Override
    public boolean markAsRead(Integer notifyId) {
        return notifyDao.markAsRead(notifyId) > 0;
    }

    @Override
    public void sendNotify(Integer authorId, String type, String content) {
        sendNotify(authorId, type, content, null);
    }

    @Override
    public void sendNotify(Integer authorId, String type, String content, Integer articleId) {
        Notify notify = new Notify();
        notify.setAuthorId(authorId);
        notify.setType(type);
        notify.setContent(content);
        notify.setIsRead(0);
        notify.setCreateTime(new Date());
        notify.setArticleId(articleId);
        notifyDao.insertNotify(notify);
    }

    @Override
    public void sendNotifyToAdmin(String type, String content) {
        sendNotifyToAdmin(type, content, null);
    }

    @Override
    public void sendNotifyToAdmin(String type, String content, Integer articleId) {
        List<Integer> adminIds = userDao.selectAdminIds();  // 需要 UserDao 中有此方法
        for (Integer adminId : adminIds) {
            sendNotify(adminId, type, content, articleId);
        }
    }

    @Override
    public boolean deleteNotify(Integer notifyId) {
        return notifyDao.deleteNotify(notifyId) > 0;
    }

    @Override
    public boolean clearNotifies(Integer authorId) {
        return notifyDao.clearNotifies(authorId) > 0;
    }
}