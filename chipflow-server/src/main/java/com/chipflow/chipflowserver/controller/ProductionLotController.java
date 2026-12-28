
package com.chipflow.chipflowserver.controller;

import com.chipflow.chipflowserver.common.ApiResponse;
import com.chipflow.chipflowserver.dto.ProductionLotCreateDTO;
import com.chipflow.chipflowserver.dto.ProductionLotUpdateDTO;
import com.chipflow.chipflowserver.entity.OperationTask;
import com.chipflow.chipflowserver.entity.ProductionLot;
import com.chipflow.chipflowserver.service.OperationTaskService;
import com.chipflow.chipflowserver.service.ProductionLotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/production-lots")
@RequiredArgsConstructor
public class ProductionLotController {

    private final ProductionLotService productionLotService;
    private final OperationTaskService operationTaskService;

    /**
     * 查询全部生产批次
     */
    @GetMapping
    public ApiResponse<List<ProductionLot>> findAll() {
        return ApiResponse.success(
                productionLotService.findAll()
        );
    }

    /**
     * 根据工单查询批次
     */
    @GetMapping("/work-order/{workOrderId}")
    public ApiResponse<List<ProductionLot>> findByWorkOrderId(
            @PathVariable Long workOrderId
    ) {
        return ApiResponse.success(
                productionLotService.findByWorkOrderId(workOrderId)
        );
    }

    /**
     * 查询批次详情
     */
    @GetMapping("/{id}")
    public ApiResponse<ProductionLot> findById(
            @PathVariable Long id
    ) {
        return ApiResponse.success(
                productionLotService.findById(id)
        );
    }

    /**
     * 根据生产批次查询全部工序任务
     */
    @GetMapping("/{id}/operation-tasks")
    public ApiResponse<List<OperationTask>> findOperationTasks(
            @PathVariable Long id
    ) {
        return ApiResponse.success(
                operationTaskService.findByLotId(id)
        );
    }

    /**
     * 为没有工序任务的生产中批次补生成任务
     */
    @PostMapping("/{id}/operation-tasks/generate")
    public ApiResponse<Void> generateMissingTasks(
            @PathVariable Long id
    ) {
        operationTaskService.generateMissingTasks(id);

        return ApiResponse.success(
                "工序任务补生成成功",
                null
        );
    }

    /**
     * 创建生产批次
     */
    @PostMapping
    public ApiResponse<ProductionLot> create(
            @Valid @RequestBody ProductionLotCreateDTO dto
    ) {
        return ApiResponse.success(
                "生产批次创建成功",
                productionLotService.create(dto)
        );
    }

    /**
     * 修改生产批次
     */
    @PutMapping("/{id}")
    public ApiResponse<ProductionLot> update(
            @PathVariable Long id,
            @Valid @RequestBody ProductionLotUpdateDTO dto
    ) {
        return ApiResponse.success(
                "生产批次修改成功",
                productionLotService.update(id, dto)
        );
    }

    /**
     * 启动生产
     */
    @PutMapping("/{id}/start")
    public ApiResponse<Void> startProduction(
            @PathVariable Long id
    ) {
        productionLotService.startProduction(id);

        return ApiResponse.success(
                "生产批次已启动",
                null
        );
    }

    /**
     * 暂停生产
     */
    @PutMapping("/{id}/hold")
    public ApiResponse<Void> hold(
            @PathVariable Long id
    ) {
        productionLotService.hold(id);

        return ApiResponse.success(
                "生产批次已暂停",
                null
        );
    }

    /**
     * 恢复生产
     */
    @PutMapping("/{id}/resume")
    public ApiResponse<Void> resume(
            @PathVariable Long id
    ) {
        productionLotService.resume(id);

        return ApiResponse.success(
                "生产批次已恢复",
                null
        );
    }

    /**
     * 删除生产批次
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        productionLotService.delete(id);
        return ApiResponse.success("生产批次删除成功", null);
    }
}