package com.taskflow.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

                @NotBlank(message = "用户名不能为空") @Size(min = 3, max = 20, message = "用户名长度应为3-20个字符") String username,

                @NotBlank(message = "密码不能为空") @Size(min = 6, max = 32, message = "密码长度应为6-32个字符") String password,

                @Size(max = 50, message = "昵称不能超过50个字符") String nickname) {

        public RegisterRequest {
                username = username == null ? null : username.trim();

                nickname = nickname == null || nickname.isBlank()
                                ? null
                                : nickname.trim();
        }
}