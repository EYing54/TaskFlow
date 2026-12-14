package com.taskflow.backend.controller;

import java.nio.charset.StandardCharsets;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.taskflow.backend.constants.AuthConstants;
import com.taskflow.backend.dto.CurrentUserResponse;
import com.taskflow.backend.dto.LoginRequest;
import com.taskflow.backend.dto.MessageResponse;
import com.taskflow.backend.dto.RegisterRequest;
import com.taskflow.backend.entity.User;
import com.taskflow.backend.exception.BusinessException;
import com.taskflow.backend.service.UserService;

@RestController
public class AuthController {

        private final UserService userService;

        public AuthController(UserService userService) {

                this.userService = userService;
        }

        /**
         * 用户注册
         */
        @PostMapping("/register")
        public ResponseEntity<MessageResponse> register(
                        @Valid @RequestBody RegisterRequest registerRequest) {

                String username = registerRequest.username();
                String password = registerRequest.password();
                String nickname = registerRequest.nickname();

                // BCrypt密码长度校验
                if (password.getBytes(StandardCharsets.UTF_8).length > 72) {

                        throw new BusinessException(
                                        HttpStatus.BAD_REQUEST,
                                        "密码字节长度不能超过72");
                }

                if (nickname == null) {
                        nickname = username;
                }

                if (!userService.register(
                                username,
                                password,
                                nickname)) {

                        throw new BusinessException(
                                        HttpStatus.CONFLICT,
                                        "用户名已被注册");
                }

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(new MessageResponse("注册成功"));
        }

        /**
         * 用户登录
         */
        @PostMapping("/login")
        public ResponseEntity<MessageResponse> login(

                        @Valid @RequestBody LoginRequest loginRequest,

                        HttpServletRequest httpRequest) {

                User user = userService.authenticate(
                                loginRequest.username(),
                                loginRequest.password());

                if (user == null) {

                        throw new BusinessException(
                                        HttpStatus.UNAUTHORIZED,
                                        "用户名或密码错误");
                }

                HttpSession session = httpRequest.getSession(true);

                httpRequest.changeSessionId();

                session.setAttribute(
                                AuthConstants.USER_ID,
                                user.getId());

                return ResponseEntity.ok(
                                new MessageResponse("登录成功"));
        }

        /**
         * 获取当前登录用户
         */
        @GetMapping("/auth/me")
        public ResponseEntity<CurrentUserResponse> currentUser(
                        HttpServletRequest httpRequest) {

                HttpSession session = httpRequest.getSession(false);

                if (session == null
                                || !(session.getAttribute(
                                                AuthConstants.USER_ID) instanceof Long userId)) {

                        throw new BusinessException(
                                        HttpStatus.UNAUTHORIZED,
                                        "未登录");
                }

                User user = userService.findById(userId);

                if (user == null) {

                        session.invalidate();

                        throw new BusinessException(
                                        HttpStatus.UNAUTHORIZED,
                                        "登录状态已失效");
                }

                String nickname = user.getNickname();

                if (nickname == null || nickname.isBlank()) {
                        nickname = user.getUsername();
                }

                return ResponseEntity.ok(
                                new CurrentUserResponse(
                                                user.getId(),
                                                user.getUsername(),
                                                nickname));
        }

        /**
         * 退出登录
         */
        @PostMapping("/logout")
        public ResponseEntity<MessageResponse> logout(
                        HttpServletRequest httpRequest) {

                HttpSession session = httpRequest.getSession(false);

                if (session != null) {
                        session.invalidate();
                }

                return ResponseEntity.ok(
                                new MessageResponse("退出成功"));
        }
}