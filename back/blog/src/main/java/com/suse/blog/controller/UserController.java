package com.suse.blog.controller;


import com.suse.blog.common.PageResult;
import com.suse.blog.entity.User;
import com.suse.blog.service.NotifyService;
import com.suse.blog.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private NotifyService notifyService;

    @Value("${blog.avatar.upload-path}")
    private String uploadPath;

    @Value("${blog.avatar.access-path}")
    private String accessPath;


    // 注册
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody User user) {
        Map<String, Object> result = new HashMap<>();
        // 基础校验
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            result.put("code", 400);
            result.put("msg", "用户名不能为空");
            return result;
        }
        if (user.getPassword() == null || user.getPassword().length() < 6) {
            result.put("code", 400);
            result.put("msg", "密码长度至少6位");
            return result;
        }
        // 执行注册
        boolean success = userService.register(user);
        if (success) {
            result.put("code", 200);
            result.put("msg", "注册成功");
        } else {
            result.put("code", 409);
            result.put("msg", "用户名或邮箱已存在");
        }
        return result;
    }

    // 查询所有用户(可分页查询)
    @GetMapping
    public Map<String, Object> listUsers(@RequestParam(required = false) String keyword,
                                         @RequestParam(defaultValue = "1") Integer pageNum,
                                         @RequestParam(defaultValue = "10") Integer pageSize) {
        // 调用 Service 的分页方法
        PageResult<User> pageResult = userService.findUsersByPage(keyword, pageNum, pageSize);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", pageResult);
        return result;
    }

    // 根据ID查询单个用户（用于编辑页面）
    @GetMapping("/{id}")
    public Map<String, Object> getUserById(@PathVariable Integer id) {
        User user = userService.findById(id);
        Map<String, Object> result = new HashMap<>();
        if (user != null) {
            result.put("code", 200);
            Map<String, Object> data = new HashMap<>();
            data.put("id", user.getId());
            data.put("username", user.getUsername());
            data.put("authorname", user.getAuthorname());
            data.put("brief", user.getBrief());
            data.put("email", user.getEmail());
            data.put("sex", user.getSex());
            data.put("avatar", user.getAvatar());
            data.put("regtime", user.getRegtime());
            data.put("articleCount", user.getArticleCount());
            data.put("permission", user.getPermission());
            data.put("status", user.getStatus());
            result.put("data", data);
        } else {
            result.put("code", 404);
            result.put("msg", "用户不存在");
        }
        return result;
    }

    // 更新用户信息
    @PutMapping("/{id}")
    public Map<String, Object> updateUser(@PathVariable Integer id, @RequestBody User user) {
        Map<String, Object> result = new HashMap<>();
        user.setId(id);
        // 这里不允许更新用户名、密码、注册时间、统计字段
        boolean success = userService.updateUser(user);
        if (success) {
            result.put("code", 200);
            result.put("msg", "更新成功");
        } else {
            result.put("code", 500);
            result.put("msg", "更新失败");
        }
        return result;
    }

    // 删除用户
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteUser(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        boolean success = userService.deleteUser(id);
        if (success) {
            result.put("code", 200);
            result.put("msg", "删除成功");
        } else {
            result.put("code", 500);
            result.put("msg", "删除失败");
        }
        return result;
    }

    //批量删除
    @DeleteMapping("/batch")
    public Map<String, Object> batchDeleteUsers(@RequestBody List<Integer> ids) {
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        for (Integer id : ids) {
            if (userService.deleteUser(id)) {
                successCount++;
            }
        }
        result.put("code", 200);
        result.put("msg", "成功删除 " + successCount + " 个用户");
        return result;
    }

    // 修改用户状态（启用/封禁）
    @PutMapping("/{id}/status")
    public Map<String, Object> updateUserStatus(@PathVariable Integer id, @RequestParam Integer status) {
        Map<String, Object> result = new HashMap<>();
        boolean success = userService.updateUserStatus(id, status);
        if (success) {
            // 发送通知
            User user = userService.findById(id);
            notifyService.sendNotify(user.getId(), "audit",
                    status == 1 ? "您的账号已被管理员启用" : "您的账号已被管理员封禁，如有疑问请联系管理员");
            result.put("code", 200);
            result.put("msg", status == 1 ? "已启用" : "已封禁");
        } else {
            result.put("code", 500);
            result.put("msg", "操作失败");
        }
        return result;
    }


    //头像上传
    @PostMapping("/{id}/avatar")
    public Map<String, Object> uploadAvatar(@PathVariable Integer id,
                                            @RequestParam("avatar") MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        // 1. 校验文件是否为空
        if (file.isEmpty()) {
            result.put("code", 400);
            result.put("msg", "上传文件不能为空");
            return result;
        }

        // 2. 校验文件类型
        String originalName = file.getOriginalFilename();
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            result.put("code", 400);
            result.put("msg", "只支持图片格式");
            return result;
        }

        // 3. 校验文件大小（限制2MB）
        if (file.getSize() > 2 * 1024 * 1024) {
            result.put("code", 400);
            result.put("msg", "图片大小不能超过2MB");
            return result;
        }

        // 4. 生成唯一文件名（保留原始扩展名）
        String ext = "";
        if (originalName != null && originalName.contains(".")) {
            ext = originalName.substring(originalName.lastIndexOf("."));
        }
        String newFileName = id + "_" + System.currentTimeMillis() + ext;
        File dest = new File(uploadPath + newFileName);

        // 5. 确保上传目录存在
        File parentDir = dest.getParentFile();
        if (!parentDir.exists()) {
            parentDir.mkdirs();
        }

        // 6. 保存文件
        try {
            file.transferTo(dest);
        } catch (IOException e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "文件保存失败");
            return result;
        }

        // 7. 更新数据库中的头像路径（存储相对URL路径）
        String avatarUrl = accessPath + newFileName;
        boolean updated = userService.updateAvatar(id, avatarUrl);
        if (!updated) {
            // 如果数据库更新失败，删除已上传的文件
            dest.delete();
            result.put("code", 500);
            result.put("msg", "数据库更新失败");
            return result;
        }

        result.put("code", 200);
        result.put("msg", "头像更新成功");
        result.put("data", avatarUrl);
        return result;
    }
}
