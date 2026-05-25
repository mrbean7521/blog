package com.suse.blog.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${blog.avatar.upload-path}")
    private String avatarUploadPath;
    @Value("${blog.avatar.access-path}")
    private String avatarAccessPath;

    @Value("${blog.image.upload-path}")
    private String imageUploadPath;
    @Value("${blog.image.access-path}")
    private String imageAccessPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(avatarAccessPath + "**")
                .addResourceLocations("file:" + avatarUploadPath);
        registry.addResourceHandler(imageAccessPath + "**")
                .addResourceLocations("file:" + imageUploadPath);
    }


}