package com.chipflow.chipflowserver.controller;

import com.chipflow.chipflowserver.common.ApiResponse;
import com.chipflow.chipflowserver.dto.ProcessRouteCreateDTO;
import com.chipflow.chipflowserver.dto.ProcessRouteUpdateDTO;
import com.chipflow.chipflowserver.entity.ProcessRoute;
import com.chipflow.chipflowserver.service.ProcessRouteService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/process-routes")
public class ProcessRouteController {

    private final ProcessRouteService processRouteService;

    public ProcessRouteController(
            ProcessRouteService processRouteService) {
        this.processRouteService = processRouteService;
    }

    // 查询全部工艺路线
    @GetMapping
    public ApiResponse<List<ProcessRoute>> findAll() {
        return ApiResponse.success(
                processRouteService.findAll()
        );
    }

    // 查询单条工艺路线
    @GetMapping("/{id}")
    public ApiResponse<ProcessRoute> findById(
            @PathVariable Long id) {
        return ApiResponse.success(
                processRouteService.findById(id)
        );
    }

    // 新增工艺路线
    @PostMapping
    public ApiResponse<ProcessRoute> create(
            @Valid @RequestBody ProcessRouteCreateDTO dto) {
        return ApiResponse.success(
                "工艺路线新增成功",
                processRouteService.create(dto)
        );
    }

    // 修改工艺路线
    @PutMapping("/{id}")
    public ApiResponse<ProcessRoute> update(
            @PathVariable Long id,
            @Valid @RequestBody ProcessRouteUpdateDTO dto) {
        return ApiResponse.success(
                "工艺路线修改成功",
                processRouteService.update(id, dto)
        );
    }

    // 停用工艺路线
    @DeleteMapping("/{id}")
    public ApiResponse<Void> disable(
            @PathVariable Long id) {
        processRouteService.disable(id);

        return ApiResponse.success(
                "工艺路线停用成功",
                null
        );
    }
}