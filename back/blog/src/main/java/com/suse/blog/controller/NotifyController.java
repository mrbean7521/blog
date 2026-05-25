package com.suse.blog.controller;

import com.suse.blog.common.PageResult;
import com.suse.blog.entity.Notify;
import com.suse.blog.service.NotifyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifies")
@CrossOrigin(origins = "*")
public class NotifyController {

    @Autowired
    private NotifyService notifyService;

    // 获取用户通知（分页）
    @GetMapping
    public Map<String, Object> getNotifies(
            @RequestParam Integer authorId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<Notify> pageResult = notifyService.getUserNotifiesByPage(authorId, pageNum, pageSize);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", pageResult.getRows());
        result.put("total", pageResult.getTotal());
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        return result;
    }

    // 获取未读数量
    @GetMapping("/unread/count")
    public Map<String, Object> getUnreadCount(@RequestParam Integer authorId) {
        int count = notifyService.getUnreadCount(authorId);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("count", count);
        return result;
    }

    // 标记单条为已读
    @PutMapping("/{id}/read")
    public Map<String, Object> markAsRead(@PathVariable Integer id) {
        boolean success = notifyService.markAsRead(id);
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("msg", success ? "已标记为已读" : "操作失败");
        return result;
    }

    // 删除单条通知
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteNotify(@PathVariable Integer id) {
        boolean success = notifyService.deleteNotify(id);
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("msg", success ? "删除成功" : "删除失败");
        return result;
    }

    // 清空用户所有通知
    @DeleteMapping("/clear")
    public Map<String, Object> clearNotifies(@RequestParam Integer authorId) {
        boolean success = notifyService.clearNotifies(authorId);
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("msg", success ? "清空成功" : "清空失败");
        return result;
    }
}