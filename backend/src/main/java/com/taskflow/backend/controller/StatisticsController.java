package com.taskflow.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.taskflow.backend.constants.AuthConstants;
import com.taskflow.backend.dto.StatisticsResponse;
import com.taskflow.backend.service.StatisticsService;

@RestController
@RequestMapping("/api/stats")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(
            StatisticsService statisticsService) {

        this.statisticsService = statisticsService;
    }

    /**
     * 获取当前用户的统计看板数据
     */
    @GetMapping("/overview")
    public ResponseEntity<StatisticsResponse> getOverview(

            @RequestAttribute(AuthConstants.USER_ID) Long userId) {

        return ResponseEntity.ok(
                statisticsService.getOverview(userId));
    }
}