package com.taskflow.backend.controller;

import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.taskflow.backend.service.StatisticsService;

@RestController
@RequestMapping("/api/stats")
@CrossOrigin(origins = {
        "http://localhost:5173",
        "http://127.0.0.1:5173"
}, allowCredentials = "true")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    /**
     * 获取当前用户的统计看板数据
     */
    @GetMapping("/overview")
    public ResponseEntity<?> getOverview(HttpServletRequest httpRequest) {

        HttpSession session = httpRequest.getSession(false);

        if (session == null
                || !(session.getAttribute("userId") instanceof Long userId)) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "请先登录"));
        }

        return ResponseEntity.ok(
                statisticsService.getOverview(userId));
    }
}