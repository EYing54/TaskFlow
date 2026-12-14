package com.taskflow.backend.interceptor;

import java.nio.charset.StandardCharsets;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.cors.CorsUtils;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class SessionAuthInterceptor implements HandlerInterceptor {

    /**
     * 在Controller执行之前校验登录状态
     */
    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {

        // 放行跨域预检请求
        if (CorsUtils.isPreFlightRequest(request)) {
            return true;
        }

        HttpSession session = request.getSession(false);

        // 校验登录状态
        if (session == null
                || !(session.getAttribute("userId") instanceof Long userId)) {

            response.setStatus(HttpStatus.UNAUTHORIZED.value());

            response.setContentType(MediaType.APPLICATION_JSON_VALUE);

            response.setCharacterEncoding(
                    StandardCharsets.UTF_8.name());

            response.getWriter().write(
                    "{\"message\":\"请先登录\"}");

            return false;
        }

        // 保存当前请求所属的用户ID
        request.setAttribute("userId", userId);

        return true;
    }
}