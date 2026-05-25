package com.suse.blog.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
@CrossOrigin(origins = "*")
public class UploadController {

    @Value("${blog.image.upload-path}")
    private String uploadPath;      // 外部绝对路径，E:/blog/image/

    @Value("${blog.image.access-path}")
    private String accessPath;      // 访问前缀，/image/

    @PostMapping("/image")
    public Map<String, Object> uploadImage(@RequestParam("image") MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        // 1. 校验
        if (file.isEmpty()) {
            result.put("code", 400);
            result.put("msg", "上传文件不能为空");
            return result;
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            result.put("code", 400);
            result.put("msg", "只支持图片格式");
            return result;
        }
        if (file.getSize() > 2 * 1024 * 1024) {
            result.put("code", 400);
            result.put("msg", "图片大小不能超过2MB");
            return result;
        }

        // 2. 生成唯一文件名
        String originalName = file.getOriginalFilename();
        String ext = "";
        if (originalName != null && originalName.contains(".")) {
            ext = originalName.substring(originalName.lastIndexOf("."));
        }
        String newFileName = System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8) + ext;

        // 3. 确保目录存在
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        // 4. 保存文件
        File dest = new File(uploadDir, newFileName);
        try {
            file.transferTo(dest);
        } catch (IOException e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "文件保存失败");
            return result;
        }

        // 5. 返回相对路径（前端需要拼接基础地址）
        String imageUrl = accessPath + newFileName;   // 例如 "/image/123456.png"
        result.put("code", 200);
        result.put("msg", "上传成功");
        result.put("data", imageUrl);
        return result;
    }
}