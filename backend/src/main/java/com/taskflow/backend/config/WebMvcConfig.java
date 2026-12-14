package com.taskflow.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.taskflow.backend.interceptor.SessionAuthInterceptor;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final SessionAuthInterceptor sessionAuthInterceptor;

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
}