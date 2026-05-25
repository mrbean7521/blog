package com.suse.blog.dao;

import com.suse.blog.entity.Notify;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface NotifyDao {
    // 查询用户所有通知（按时间倒序）
    List<Notify> selectByAuthorId(@Param("authorId") Integer authorId);

    // 分页查询用户通知
    List<Notify> selectByAuthorIdPage(@Param("authorId") Integer authorId, @Param("offset") int offset, @Param("limit") int limit);

    // 统计用户通知总数
    int countByAuthorId(@Param("authorId") Integer authorId);

    // 插入通知
    int insertNotify(Notify notify);

    // 标记单条为已读
    int markAsRead(@Param("id") Integer id);

    // 统计未读数量
    int countUnread(@Param("authorId") Integer authorId);

    // 删除单条通知
    int deleteNotify(@Param("id") Integer id);

    // 清空用户所有通知
    int clearNotifies(@Param("authorId") Integer authorId);
}