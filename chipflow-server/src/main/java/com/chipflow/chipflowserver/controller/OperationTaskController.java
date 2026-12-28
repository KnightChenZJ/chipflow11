
package com.chipflow.chipflowserver.controller;

import com.chipflow.chipflowserver.common.ApiResponse;
import com.chipflow.chipflowserver.service.OperationTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.chipflow.chipflowserver.entity.OperationTask;
import java.util.List;

@RestController
@RequestMapping("/api/operation-tasks")
@RequiredArgsConstructor
public class OperationTaskController {

    private final OperationTaskService operationTaskService;

    /**
     * 为工序任务分配设备
     */
    @PutMapping("/{id}/equipment")
    public ApiResponse<Void> assignEquipment(
            @PathVariable Long id,
            @RequestParam Long equipmentId) {

        operationTaskService.assignEquipment(id, equipmentId);

        return ApiResponse.success("设备分配成功", null);
    }



    /**
     * 根据生产批次查询全部工序任务
     */
    @GetMapping("/lot/{lotId}")
    public ApiResponse<List<OperationTask>> findByLotId(
            @PathVariable Long lotId) {

        return ApiResponse.success(
                operationTaskService.findByLotId(lotId)
        );
    }

}
