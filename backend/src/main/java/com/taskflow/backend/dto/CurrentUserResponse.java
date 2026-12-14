package com.taskflow.backend.dto;

public record CurrentUserResponse(

        Long userId,
        String username,
        String nickname) {
}