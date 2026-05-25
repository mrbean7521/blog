package com.suse.blog.controller;

import com.suse.blog.service.LikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/likes")
@CrossOrigin(origins = "*")
public class LikeController {

    @Autowired
    private LikeService likeService;

    // 点赞
    @PostMapping("/{articleId}")
    public Map<String, Object> like(@PathVariable Integer articleId, @RequestParam Integer authorId) {
        boolean success = likeService.like(authorId, articleId);
        Map<String, Object> result = new HashMap<>();
        if (success) {
            result.put("code", 200);
            result.put("msg", "点赞成功");
        } else {
            result.put("code", 400);
            result.put("msg", "已经点过赞或操作失败");
        }
        return result;
    }

    // 取消点赞
    @DeleteMapping("/{articleId}")
    public Map<String, Object> unlike(@PathVariable Integer articleId, @RequestParam Integer authorId) {
        boolean success = likeService.unlike(authorId, articleId);
        Map<String, Object> result = new HashMap<>();
        if (success) {
            result.put("code", 200);
            result.put("msg", "取消点赞成功");
        } else {
            result.put("code", 400);
            result.put("msg", "尚未点赞或操作失败");
        }
        return result;
    }

    // 检查是否已点赞
    @GetMapping("/{articleId}/check")
    public Map<String, Object> check(@PathVariable Integer articleId, @RequestParam Integer authorId) {
        boolean liked = likeService.isLiked(authorId, articleId);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("liked", liked);
        return result;
    }
}