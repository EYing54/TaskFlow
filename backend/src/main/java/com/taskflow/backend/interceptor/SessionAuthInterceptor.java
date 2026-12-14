package com.taskflow.backend.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.cors.CorsUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import com.taskflow.backend.constants.AuthConstants;
import com.taskflow.backend.exception.BusinessException;

@Component
public class SessionAuthInterceptor implements HandlerInterceptor {

    /**
     * 在Controller执行之前校验登录状态
     */
    @Override
    public boolean preHandle(

            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) {

        if (CorsUtils.isPreFlightRequest(request)) {

            return true;
        }

        HttpSession session = request.getSession(false);

        if (session == null
                || !(session.getAttribute(
                        AuthConstants.USER_ID) instanceof Long userId)) {

            throw new BusinessException(
                    HttpStatus.UNAUTHORIZED,
                    "请先登录");
        }

        request.setAttribute(
                AuthConstants.USER_ID,
                userId);

        return true;
    }
}