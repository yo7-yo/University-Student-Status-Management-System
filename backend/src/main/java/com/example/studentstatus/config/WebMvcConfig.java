package com.example.studentstatus.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 获取项目根目录下的uploads目录
        String projectDir = System.getProperty("user.dir");
        String uploadPath = new File(projectDir, "uploads").toURI().toString();

        // 映射/uploads/**到本地上传目录
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadPath);
    }
}
