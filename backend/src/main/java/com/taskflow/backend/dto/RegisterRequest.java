package com.taskflow.backend.dto;

public record RegisterRequest(
        String username,
        String password,
        String nickname) {
}