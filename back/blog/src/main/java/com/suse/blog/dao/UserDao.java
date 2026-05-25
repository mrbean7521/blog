package com.suse.blog.dao;

import com.suse.blog.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserDao {
    // 根据用户名查询用户
    User selectByUsername(@Param("username") String username);

    // 注册相关
    // 检查用户名是否存在
    int countByUsername(@Param("username") String username);

    // 检查邮箱是否存在
    int countByEmail(@Param("email") String email);

    // 插入用户
    int insertUser(User user);

    // 查询所有用户（支持模糊搜索）
    List<User> selectAll(@Param("keyword") String keyword);
    // 根据ID查询用户
    User selectById(@Param("id") Integer id);
    // 更新用户信息
    int updateUser(User user);
    // 删除用户（物理删除）
    int deleteUser(@Param("id") Integer id);
    //更新用户头像
    int updateAvatar(@Param("id") Integer id, @Param("avatar") String avatar);
    //更新用户账号状态
    int updateUserStatus(@Param("id") Integer id, @Param("status") Integer status);
    //查询管理员id
    List<Integer> selectAdminIds();
    //统计文章数量
    int increaseArticleCount(@Param("authorId") Integer authorId, @Param("increment") int increment);
    // 减少用户的文章数量（批量删除时使用）
    int decreaseArticleCount(@Param("authorId") Integer authorId, @Param("decrement") int decrement);

    // 更新用户密码
    int updatePassword(@Param("id") Integer id, @Param("password") String password);
}