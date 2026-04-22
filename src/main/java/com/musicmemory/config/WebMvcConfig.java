package com.musicmemory.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置：CORS 等
 *
 * <p>CORS 來源透過 application-*.yml 設定 {@code app.cors.allowed-origins}，
 * 預設包含本機 Flutter Web dev port 5173。</p>
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 允許的來源（逗號分隔），對應 application.yml 的 {@code app.cors.allowed-origins}。
     * 預設值涵蓋本機 Flutter Web (5173)、Vite preview (4173)、Cursor wterm-panel (7777)，
     * 以及方便除錯的 8080 / 5500 / 3000。
     */
    @Value("${app.cors.allowed-origins:http://localhost:5173,http://localhost:4173,http://localhost:7777,http://localhost:3000,http://127.0.0.1:5173,http://127.0.0.1:7777}")
    private String allowedOrigins;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        String[] origins = allowedOrigins.split("\\s*,\\s*");
        registry.addMapping("/api/**")
                .allowedOriginPatterns(origins)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("X-Request-Id", "X-Device-Id")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
