package com.taskflow.backend.config;

import java.util.Arrays;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.taskflow.backend.constants.AuthConstants;
import com.taskflow.backend.interceptor.CsrfProtectionInterceptor;
import com.taskflow.backend.interceptor.SessionAuthInterceptor;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private static final String[] PROTECTED_PATHS = {
            "/api/tasks",
            "/api/tasks/**",
            "/api/stats",
            "/api/stats/**"
    };

    private static final String[] API_PATHS = {
            "/login",
            "/register",
            "/logout",
            "/auth/me",
            "/api/tasks",
            "/api/tasks/**",
            "/api/stats",
            "/api/stats/**"
    };

    private final SessionAuthInterceptor sessionAuthInterceptor;
    private final CsrfProtectionInterceptor csrfProtectionInterceptor;

    private final String[] allowedOrigins;

    public WebMvcConfig(
            SessionAuthInterceptor sessionAuthInterceptor,
            CsrfProtectionInterceptor csrfProtectionInterceptor,
            @Value("${taskflow.cors.allowed-origins:}") String allowedOrigins) {

        this.sessionAuthInterceptor = sessionAuthInterceptor;
        this.csrfProtectionInterceptor = csrfProtectionInterceptor;

        this.allowedOrigins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toArray(String[]::new);

        for (String origin : this.allowedOrigins) {

            if ("*".equals(origin) || "null".equals(origin)) {

                throw new IllegalArgumentException(
                        "CORS不允许使用不安全的来源配置");
            }
        }
    }

    /**
     * 注册请求拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(sessionAuthInterceptor)
                .addPathPatterns(PROTECTED_PATHS)
                .order(0);

        registry.addInterceptor(csrfProtectionInterceptor)
                .addPathPatterns(API_PATHS)
                .order(1);
    }

    /**
     * 配置跨域访问规则
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {

        // 没有配置允许来源时，不开放跨域访问
        if (allowedOrigins.length == 0) {
            return;
        }

        for (String path : API_PATHS) {

            registry.addMapping(path)
                    .allowedOrigins(allowedOrigins)
                    .allowedMethods(
                            "GET",
                            "HEAD",
                            "POST",
                            "PUT",
                            "PATCH",
                            "DELETE",
                            "OPTIONS")
                    .allowedHeaders(
                            "Content-Type",
                            "Accept",
                            AuthConstants.CSRF_HEADER)
                    .allowCredentials(true)
                    .maxAge(1800);
        }
    }
}