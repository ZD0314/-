package com.org.after.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射路径：http://localhost:8080/files/xxx.jpg
        // 物理路径：项目根目录/files/
        // 注意：file: 后面必须有三个斜杠 /// 或者 file:D:/... 但为了跨平台，我们用 System.getProperty
        String path = System.getProperty("user.dir") + "/files/";
        registry.addResourceHandler("/files/**")
                .addResourceLocations("file:" + path);
    }
}