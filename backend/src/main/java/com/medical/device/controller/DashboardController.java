package com.medical.device.controller;

import com.medical.device.common.Result;
import com.medical.device.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/dashboard/stats")
    public Result<Map<String, Object>> stats() {
        return Result.success(dashboardService.stats());
    }
}
