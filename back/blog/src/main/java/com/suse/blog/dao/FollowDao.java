package com.suse.blog.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface FollowDao {
    // 检查是否已关注
    int existsFollow(@Param("followId") Integer followId, @Param("followedId") Integer followedId);

    // 插入关注
    int insertFollow(@Param("followId") Integer followId, @Param("followedId") Integer followedId);

    // 取消关注
    int deleteFollow(@Param("followId") Integer followId, @Param("followedId") Integer followedId);

    // 查询用户的关注列表（他关注了谁）
    List<Integer> selectFollowIds(@Param("followId") Integer followId);

    // 查询用户的粉丝列表（谁关注了他）
    List<Integer> selectFollowerIds(@Param("followedId") Integer followedId);

    // 统计关注数
    int countFollow(@Param("followId") Integer followId);

    // 统计粉丝数
    int countFollower(@Param("followedId") Integer followedId);

    // 删除与某用户相关的所有关注关系（无论是关注者还是被关注者）
    int deleteByAuthorId(@Param("authorId") Integer authorId);
}