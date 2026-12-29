package com.chipflow.chipflowserver.controller;

import com.chipflow.chipflowserver.common.ApiResponse;
import com.chipflow.chipflowserver.dto.ChipRegisterRequest;
import com.chipflow.chipflowserver.service.ChipService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/chips")
@RequiredArgsConstructor
public class ChipController {
    private final ChipService chipService;

    @GetMapping
    public ApiResponse<Map<String, Object>> search(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(chipService.search(keyword, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long id) {
        return ApiResponse.success(chipService.detail(id));
    }

    @PostMapping
    public ApiResponse<Integer> register(@Valid @RequestBody ChipRegisterRequest request) {
        return ApiResponse.success("芯片登记成功", chipService.register(request));
    }
}
