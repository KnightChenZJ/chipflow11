package com.chipflow.chipflowserver.controller;

import com.chipflow.chipflowserver.common.ApiResponse;
import com.chipflow.chipflowserver.entity.ProductionLine;
import com.chipflow.chipflowserver.mapper.ProductionLineMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/production-lines")
@RequiredArgsConstructor
public class ProductionLineController {

    private final ProductionLineMapper productionLineMapper;

    @GetMapping("/active")
    public ApiResponse<List<ProductionLine>> findActive() {
        return ApiResponse.success(productionLineMapper.findAllActive());
    }
}
