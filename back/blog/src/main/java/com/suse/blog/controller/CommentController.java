package com.suse.blog.controller;

import com.suse.blog.common.PageResult;
import com.suse.blog.entity.Comment;
import com.suse.blog.service.CommentService;
import com.suse.blog.service.NotifyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comments")
@CrossOrigin(origins = "*")
public class CommentController {

    @Autowired
    private CommentService commentService;
    @Autowired
    private NotifyService notifyService;

    // 获取文章的所有评论
    @GetMapping("/article/{articleId}")
    public Map<String, Object> getComments(@PathVariable Integer articleId) {
        List<Comment> list = commentService.getCommentsByArticle(articleId);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", list);
        return result;
    }

    // 发表评论（或回复）
    @PostMapping
    public Map<String, Object> addComment(@RequestBody Comment comment) {
        System.out.println("[后端] 收到评论请求，parentId = " + comment.getParentId() + "，类型: " +
                (comment.getParentId() == null ? "null" : comment.getParentId().getClass().getSimpleName()));

        Map<String, Object> result = new HashMap<>();
        if (comment.getContent() == null || comment.getContent().trim().isEmpty()) {
            result.put("code", 400); result.put("msg", "评论内容不能为空");
            return result;
        }
        boolean success = commentService.addComment(comment);
        result.put("code", success ? 200 : 500);
        result.put("msg", success ? "评论成功" : "评论失败");
        return result;
    }

    // 删除评论（软删除）
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteComment(@PathVariable Integer id) {
        boolean success = commentService.deleteComment(id);
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("msg", success ? "删除成功" : "删除失败");
        return result;
    }

    // 管理员获取所有评论（支持状态、文章标题、评论人昵称筛选）
    @GetMapping("/admin/list")
    public Map<String, Object> listAllComments(@RequestParam(required = false) Integer status,
                                               @RequestParam(required = false) String articleTitle,
                                               @RequestParam(required = false) String authorName,
                                               @RequestParam(defaultValue = "1") Integer pageNum,
                                               @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<Comment> pageResult = commentService.findByCondition(status, articleTitle, authorName, pageNum, pageSize);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", pageResult);
        return result;
    }

    // 审核评论（改变状态）
    @PutMapping("/{id}/audit")
    public Map<String, Object> auditComment(@PathVariable Integer id, @RequestParam Integer status) {
        if (status != 1 && status != 0) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 400);
            result.put("msg", "状态值错误");
            return result;
        }
        boolean success = commentService.auditComment(id, status);
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("msg", success ? "操作成功" : "操作失败");
        return result;
    }

    //批量删除
    @DeleteMapping("/batch")
    public Map<String, Object> batchDeleteComments(@RequestBody List<Integer> ids) {
        boolean success = commentService.batchDeleteComments(ids);
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("msg", success ? "批量删除成功" : "批量删除失败");
        return result;
    }
}