package com.suse.blog.controller;

import com.suse.blog.entity.User;
import com.suse.blog.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class LoginController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Map<String, Object> login(@RequestParam String username,
                                     @RequestParam String password) {
        Map<String, Object> result = new HashMap<>();
        User user = userService.login(username, password);
        if (user != null) {
            if (user.getStatus() != 1) {
                result.put("code", 403);
                result.put("msg", "账号已被封禁，请联系管理员");
                return result;
            }
            result.put("code", 200);
            result.put("msg", "登录成功");
            Map<String, Object> userInfo = new HashMap<>();   // 构建用户信息Map，仅返回前端需要的字段
            userInfo.put("id", user.getId());
            userInfo.put("username", user.getUsername());
            userInfo.put("nickname", user.getAuthorname());
            userInfo.put("email", user.getEmail());
            userInfo.put("avatar", user.getAvatar());
            userInfo.put("sex", user.getSex());
            userInfo.put("regtime", user.getRegtime());
            userInfo.put("permission", user.getPermission());
            userInfo.put("brief", user.getBrief());
            result.put("data", userInfo);                     // 将用户信息放入data字段
        } else {
            result.put("code", 401);
            result.put("msg", "用户名或密码错误");
        }
        return result;
    }
}
