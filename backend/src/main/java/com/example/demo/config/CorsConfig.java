package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 全局跨域配置。
 *
 * 数据流中的位置：浏览器的同源策略校验发生在请求发出之前 / 响应到达 JS 之前。
 * 前端 Vite 开发服务器（5173）已经配置了 /api 代理，正常情况下请求是发给 5173 再转发到 8080，
 * 不会触发跨域；这里保留跨域配置，方便你直接把 baseURL 改成 http://localhost:8080/api 调试。
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                // 只放行本地前端开发地址，不要在生产环境用 "*" 配合 allowCredentials
                .allowedOrigins("http://localhost:5173", "http://127.0.0.1:5173")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
