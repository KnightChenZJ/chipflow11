
package com.chipflow.chipflowserver.controller;

import com.chipflow.chipflowserver.common.ApiResponse;
import com.chipflow.chipflowserver.dto.ProcessStepCreateDTO;
import com.chipflow.chipflowserver.dto.ProcessStepUpdateDTO;
import com.chipflow.chipflowserver.entity.ProcessStep;
import com.chipflow.chipflowserver.service.ProcessStepService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ProcessStepController {

    private final ProcessStepService stepService;

    public ProcessStepController(ProcessStepService stepService) {
        this.stepService = stepService;
    }

    /**
     * 查询指定版本下的全部工序
     */
    @GetMapping("/process-route-versions/{versionId}/steps")
    public ApiResponse<List<ProcessStep>> findByVersionId(
            @PathVariable Long versionId) {
        return ApiResponse.success(
                stepService.findByRouteVersionId(versionId));
    }

    /**
     * 新增工序
     */
    @PostMapping("/process-route-versions/{versionId}/steps")
    public ApiResponse<ProcessStep> create(
            @PathVariable Long versionId,
            @Valid @RequestBody ProcessStepCreateDTO dto) {
        return ApiResponse.success(
                "工序新增成功",
                stepService.create(versionId, dto));
    }

    /**
     * 修改工序
     */
    @PutMapping("/process-steps/{id}")
    public ApiResponse<ProcessStep> update(
            @PathVariable Long id,
            @Valid @RequestBody ProcessStepUpdateDTO dto) {
        return ApiResponse.success(
                "工序修改成功",
                stepService.update(id, dto));
    }

    /**
     * 删除工序
     */
    @DeleteMapping("/process-steps/{id}")
    public ApiResponse<Void> delete(
            @PathVariable Long id) {
        stepService.delete(id);
        return ApiResponse.success("工序删除成功", null);
    }
}
