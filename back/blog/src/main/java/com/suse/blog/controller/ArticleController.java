package com.suse.blog.controller;

import com.suse.blog.common.PageResult;
import com.suse.blog.entity.Article;
import com.suse.blog.entity.User;
import com.suse.blog.service.ArticleService;
import com.suse.blog.service.NotifyService;
import com.suse.blog.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/articles")
@CrossOrigin(origins = "*")
public class ArticleController {

    @Autowired
    private ArticleService articleService;
    @Autowired
    private NotifyService notifyService;
    @Autowired
    private UserService userService;

    // 前端展示（已审核通过的文章，支持分页）
    @GetMapping
    public Map<String, Object> listPublished(@RequestParam(required = false) String title,
                                             @RequestParam(required = false) String type,
                                             @RequestParam(defaultValue = "1") Integer pageNum,
                                             @RequestParam(defaultValue = "8") Integer pageSize) {
        PageResult<Article> pageResult = articleService.findPublished(title, type, pageNum, pageSize);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", pageResult);
        return result;
    }

    // 管理员查询所有（包含审核中）
    @GetMapping("/admin")
    public Map<String, Object> listAllForAdmin(@RequestParam(required = false) String title,
                                               @RequestParam(required = false) String type,
                                               @RequestParam(required = false) Integer status,
                                               @RequestParam(defaultValue = "1") Integer pageNum,
                                               @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<Article> pageResult = articleService.findByCondition(title, type, status, pageNum, pageSize);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", pageResult);
        return result;
    }

    // 按状态查询
    @GetMapping("/status/{status}")
    public Map<String, Object> listByStatus(@PathVariable Integer status) {
        Map<String, Object> result = new HashMap<>();
        List<Article> list = articleService.findByStatus(status);
        result.put("code", 200);
        result.put("data", list);
        return result;
    }

    // 文章详情
    @GetMapping("/{id}")
    public Map<String, Object> getArticle(@PathVariable Integer id,
                                          @RequestParam(required = false) Integer authorId) {
        Map<String, Object> result = new HashMap<>();
        Article article = articleService.findById(id);
        if (article == null) {
            result.put("code", 404);
            result.put("msg", "文章不存在");
            return result;
        }
        boolean isAdmin = false;
        boolean isAuthor = false;
        if (authorId != null) {
            User user = userService.findById(authorId);
            isAdmin = (user != null && user.getPermission() == 1);
            isAuthor = (user != null && user.getId().equals(article.getAuthorId()));
        }
        // 允许查看的条件：已发布 或者 是作者 或者 是管理员
        if (article.getStatus() == 1 || isAuthor || isAdmin) {
            result.put("code", 200);
            result.put("data", article);
        } else {
            result.put("code", 403);
            result.put("msg", "文章未审核或无权查看");
        }
        return result;
    }

    // 获取某个用户的所有文章（不限状态，供作者本人查看）
    @GetMapping("/user/{authorId}")
    public Map<String, Object> getArticlesByUser(@PathVariable Integer authorId) {
        List<Article> list = articleService.findByAuthorId(authorId);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", list);
        return result;
    }

    // 发布文章（用户提交，状态审核中）
    @PostMapping
    public Map<String, Object> addArticle(@RequestBody Article article) {
        Map<String, Object> result = new HashMap<>();

        if (article.getTitle() == null || article.getTitle().trim().isEmpty()) {
            result.put("code", 400); result.put("msg", "标题不能为空"); return result;
        }
        if (article.getBrief() == null || article.getBrief().trim().isEmpty()) {
            result.put("code", 400); result.put("msg", "简介不能为空"); return result;
        }
        if (article.getContent() == null || article.getContent().trim().isEmpty()) {
            result.put("code", 400); result.put("msg", "内容不能为空"); return result;
        }
        boolean success = articleService.addArticle(article);
        if (success) {
            // 发送通知给所有管理员
//            notifyService.sendNotifyToAdmin("audit",
//                    "用户 " + article.getAuthorId() + " 发布了新文章《" + article.getTitle() + "》，请审核。");
            result.put("code", 200);
            result.put("msg", "发布成功，等待管理员审核");
        } else {
            result.put("code", 500);
            result.put("msg", "发布失败");
        }
        return result;
    }

    // 更新文章
    @PutMapping("/{id}")
    public Map<String, Object> updateArticle(@PathVariable Integer id,
                                             @RequestBody Article article,
                                             @RequestParam(required = false) Integer authorId) {
        Map<String, Object> result = new HashMap<>();
        Article existing = articleService.findById(id);
        if (existing == null) {
            result.put("code", 404);
            result.put("msg", "文章不存在");
            return result;
        }
        // 权限校验：只有作者或管理员可以修改
        boolean isAuthor = (authorId != null && existing.getAuthorId().equals(authorId));
        boolean isAdmin = false;
        if (authorId != null) {
            User user = userService.findById(authorId);
            isAdmin = (user != null && user.getPermission() == 1);
        }
        if (!isAuthor && !isAdmin) {
            result.put("code", 403);
            result.put("msg", "无权修改该文章");
            return result;
        }

        // 更新字段（不允许修改 authorId, pubtime, likeCount 等）
        existing.setTitle(article.getTitle());
        existing.setBrief(article.getBrief());
        existing.setContent(article.getContent());
        existing.setType(article.getType());
        existing.setStatus(0); // 修改后重置为审核中
        boolean success = articleService.updateArticle(existing);
        if (success) {
            // 获取作者昵称
            User author = userService.findById(existing.getAuthorId());
            String authorName = author != null ? author.getAuthorname() : "用户" + existing.getAuthorId();
            // 发送通知给所有管理员（带文章ID）
            notifyService.sendNotifyToAdmin("audit",
                    authorName + " 修改了文章《" + existing.getTitle() + "》，请重新审核。",
                    existing.getId());
            result.put("code", 200);
            result.put("msg", "修改成功，等待管理员审核");
        } else {
            result.put("code", 500);
            result.put("msg", "更新失败");
        }
        return result;
    }



    // 审核文章（管理员）
    @PutMapping("/{id}/audit")
    public Map<String, Object> auditArticle(@PathVariable Integer id, @RequestParam Integer status) {
        if (status != 1 && status != 2) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 400); result.put("msg", "审核状态错误");
            return result;
        }
        boolean success = articleService.auditArticle(id, status);
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("msg", success ? (status == 1 ? "审核通过" : "已拒绝") : "审核失败");
        return result;
    }

    // 管理员将已发布的文章退回审核状态（作者收到通知后自行修改）
    @PutMapping("/{id}/revert-audit")
    public Map<String, Object> revertToAudit(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        Article article = articleService.findById(id);
        if (article == null || article.getStatus() != 1) {
            result.put("code", 400);
            result.put("msg", "只能退回已发布的文章");
            return result;
        }
        article.setStatus(0);
        boolean success = articleService.updateArticle(article);
        if (success) {
            notifyService.sendNotify(article.getAuthorId(), "audit",
                    "您的文章《" + article.getTitle() + "》因内容不妥已被管理员退回审核，请修改后重新提交。",
                    article.getId()); // 传入文章ID
            result.put("code", 200);
            result.put("msg", "已退回审核状态，作者将收到通知");
        } else {
            result.put("code", 500);
            result.put("msg", "操作失败");
        }
        return result;
    }

    // 删除文章
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteArticle(@PathVariable Integer id) {
        boolean success = articleService.deleteArticle(id);
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("msg", success ? "删除成功" : "删除失败");
        return result;
    }

    //批量删除
    @DeleteMapping("/batch")
    public Map<String, Object> batchDeleteArticles(@RequestBody List<Integer> ids) {
        boolean success = articleService.batchDeleteArticles(ids);
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("msg", success ? "批量删除成功" : "批量删除失败");
        return result;
    }


}