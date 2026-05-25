package com.suse.blog.controller;

import com.suse.blog.service.FollowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/follows")
@CrossOrigin(origins = "*")
public class FollowController {

    @Autowired
    private FollowService followService;

    // 关注用户
    @PostMapping
    public Map<String, Object> follow(@RequestParam Integer followId, @RequestParam Integer followedId) {
        boolean success = followService.follow(followId, followedId);
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 400);
        result.put("msg", success ? "关注成功" : "已关注或操作失败");
        return result;
    }

    // 取消关注
    @DeleteMapping
    public Map<String, Object> unfollow(@RequestParam Integer followId, @RequestParam Integer followedId) {
        boolean success = followService.unfollow(followId, followedId);
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 400);
        result.put("msg", success ? "取消关注成功" : "未关注或操作失败");
        return result;
    }

    // 检查是否已关注
    @GetMapping("/check")
    public Map<String, Object> isFollowing(@RequestParam Integer followId, @RequestParam Integer followedId) {
        boolean following = followService.isFollowing(followId, followedId);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("following", following);
        return result;
    }

    // 获取关注列表（用户关注了哪些人）
    @GetMapping("/{followId}/following")
    public Map<String, Object> getFollowing(@PathVariable Integer followId) {
        List<Integer> list = followService.getFollowIds(followId);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", list);
        return result;
    }

    // 获取粉丝列表（谁关注了该用户）
    @GetMapping("/{followedId}/followers")
    public Map<String, Object> getFollowers(@PathVariable Integer followedId) {
        List<Integer> list = followService.getFollowerIds(followedId);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", list);
        return result;
    }

    // 获取关注数
    @GetMapping("/{followId}/count/following")
    public Map<String, Object> getFollowCount(@PathVariable Integer followId) {
        int count = followService.getFollowCount(followId);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("count", count);
        return result;
    }

    // 获取粉丝数
    @GetMapping("/{followedId}/count/followers")
    public Map<String, Object> getFollowerCount(@PathVariable Integer followedId) {
        int count = followService.getFollowerCount(followedId);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("count", count);
        return result;
    }
}