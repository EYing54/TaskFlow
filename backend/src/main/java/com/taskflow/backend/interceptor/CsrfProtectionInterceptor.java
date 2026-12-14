package com.taskflow.backend.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.taskflow.backend.constants.AuthConstants;
import com.taskflow.backend.exception.BusinessException;

@Component
public class CsrfProtectionInterceptor implements HandlerInterceptor {

    /**
     * 校验非安全HTTP方法的自定义请求头
     */
    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) {

        String method = request.getMethod();

        // 不修改资源状态的请求直接放行
        if ("GET".equals(method)
                || "HEAD".equals(method)
                || "OPTIONS".equals(method)) {

            return true;
        }

        String requestHeader = request.getHeader(AuthConstants.CSRF_HEADER);

        if (!AuthConstants.CSRF_HEADER_VALUE.equals(requestHeader)) {

            throw new BusinessException(
                    HttpStatus.FORBIDDEN,
                    "请求安全校验失败");
        }

        return true;
    }
}