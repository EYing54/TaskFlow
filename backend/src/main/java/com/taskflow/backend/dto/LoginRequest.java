package com.taskflow.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(

                @NotBlank(message = "用户名和密码不能为空") String username,

                @NotBlank(message = "用户名和密码不能为空") String password) {

        public LoginRequest {
                username = username == null ? null : username.trim();
        }
}