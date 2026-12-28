
package com.chipflow.chipflowserver.controller;

import com.chipflow.chipflowserver.common.ApiResponse;
import com.chipflow.chipflowserver.dto.ProcessRouteVersionCreateDTO;
import com.chipflow.chipflowserver.dto.ProcessRouteVersionUpdateDTO;
import com.chipflow.chipflowserver.entity.ProcessRouteVersion;
import com.chipflow.chipflowserver.service.ProcessRouteVersionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ProcessRouteVersionController {

    private final ProcessRouteVersionService versionService;

    public ProcessRouteVersionController(
            ProcessRouteVersionService versionService) {
        this.versionService = versionService;
    }

    /**
     * 查询某条工艺路线的全部版本
     */
    @GetMapping("/process-routes/{routeId}/versions")
    public ApiResponse<List<ProcessRouteVersion>> findByRouteId(
            @PathVariable Long routeId) {
        return ApiResponse.success(
                versionService.findByRouteId(routeId));
    }

    /**
     * 查询版本详情
     */
    @GetMapping("/process-route-versions/{id}")
    public ApiResponse<ProcessRouteVersion> findById(
            @PathVariable Long id) {
        return ApiResponse.success(
                versionService.findById(id));
    }

    /**
     * 创建版本
     */
    @PostMapping("/process-routes/{routeId}/versions")
    public ApiResponse<ProcessRouteVersion> create(
            @PathVariable Long routeId,
            @Valid @RequestBody ProcessRouteVersionCreateDTO dto) {
        return ApiResponse.success(
                "工艺路线版本创建成功",
                versionService.create(routeId, dto));
    }

    /**
     * 修改草稿版本
     */
    @PutMapping("/process-route-versions/{id}")
    public ApiResponse<ProcessRouteVersion> update(
            @PathVariable Long id,
            @Valid @RequestBody ProcessRouteVersionUpdateDTO dto) {
        return ApiResponse.success(
                "工艺路线版本修改成功",
                versionService.update(id, dto));
    }

    /**
     * 发布版本
     */
    @PutMapping("/process-route-versions/{id}/release")
    public ApiResponse<Void> release(
            @PathVariable Long id) {
        versionService.release(id);
        return ApiResponse.success("工艺路线版本发布成功", null);
    }

    /**
     * 废弃版本
     */
    @PutMapping("/process-route-versions/{id}/obsolete")
    public ApiResponse<Void> obsolete(
            @PathVariable Long id) {
        versionService.obsolete(id);
        return ApiResponse.success("工艺路线版本废弃成功", null);
    }
}
