package com.chipflow.chipflowserver.controller;

import com.chipflow.chipflowserver.common.ApiResponse;
import com.chipflow.chipflowserver.mapper.DashboardMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final DashboardMapper mapper;

    @GetMapping
    @Transactional(readOnly = true)
    public ApiResponse<Map<String, Object>> overview() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("summary", mapper.summary());
        data.put("lotStatuses", mapper.lotStatuses());
        data.put("equipmentStatuses", mapper.equipmentStatuses());
        data.put("recentLots", mapper.recentLots());
        data.put("recentOrders", mapper.recentOrders());
        data.put("equipmentList", mapper.equipmentList());
        data.put("recentFailures", mapper.recentFailures());
        data.put("recentReports", mapper.recentReports());
        data.put("failureSteps", mapper.failureSteps());
        data.put("dailyReports", mapper.dailyReports());
        return ApiResponse.success(data);
    }
}
