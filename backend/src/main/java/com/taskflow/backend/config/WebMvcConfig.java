package com.taskflow.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.taskflow.backend.interceptor.SessionAuthInterceptor;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final SessionAuthInterceptor sessionAuthInterceptor;

    @Value("${taskflow.cors.allowed-origins:http://localhost:5173,http://127.0.0.1:5173}")
    private String[] allowedOrigins;

    public WebMvcConfig(
            SessionAuthInterceptor sessionAuthInterceptor) {

        this.sessionAuthInterceptor = sessionAuthInterceptor;
    }

    /**
     * 注册Session认证拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(sessionAuthInterceptor)
                .addPathPatterns(
                        "/api/tasks",
                        "/api/tasks/**",
                        "/api/stats",
                        "/api/stats/**");
    }

    /**
     * 配置跨域访问规则
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {

        String[] paths = {
                "/login",
                "/register",
                "/logout",
                "/auth/me",
                "/api/tasks",
                "/api/tasks/**",
                "/api/stats",
                "/api/stats/**"
        };

        for (String path : paths) {

            registry.addMapping(path)
                    .allowedOrigins(allowedOrigins)
                    .allowedMethods(
                            "GET",
                            "POST",
                            "PUT",
                            "PATCH",
                            "DELETE",
                            "OPTIONS")
                    .allowedHeaders("*")
                    .allowCredentials(true)
                    .maxAge(1800);
        }
    }
}