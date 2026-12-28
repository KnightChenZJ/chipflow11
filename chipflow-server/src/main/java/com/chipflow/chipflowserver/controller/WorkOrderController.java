
package com.chipflow.chipflowserver.controller;

import com.chipflow.chipflowserver.common.ApiResponse;
import com.chipflow.chipflowserver.dto.WorkOrderCreateDTO;
import com.chipflow.chipflowserver.dto.WorkOrderUpdateDTO;
import com.chipflow.chipflowserver.entity.WorkOrder;
import com.chipflow.chipflowserver.service.WorkOrderService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/work-orders")
@RequiredArgsConstructor
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    /**
     * 工单列表
     */
    @GetMapping
    public ApiResponse<List<WorkOrder>> findAll() {

        return ApiResponse.success(
                workOrderService.findAll()
        );
    }

    /**
     * 工单详情
     */
    @GetMapping("/{id}")
    public ApiResponse<WorkOrder> findById(
            @PathVariable Long id
    ) {

        return ApiResponse.success(
                workOrderService.findById(id)
        );
    }

    /**
     * 创建工单
     */
    @PostMapping
    public ApiResponse<WorkOrder> create(
            @Valid @RequestBody WorkOrderCreateDTO dto
    ) {

        return ApiResponse.success(
                "工单创建成功",
                workOrderService.create(dto)
        );
    }

    /**
     * 修改工单
     */
    @PutMapping("/{id}")
    public ApiResponse<WorkOrder> update(
            @PathVariable Long id,
            @Valid @RequestBody WorkOrderUpdateDTO dto
    ) {

        return ApiResponse.success(
                "工单修改成功",
                workOrderService.update(id, dto)
        );
    }

    /**
     * 开始生产
     */
    @PutMapping("/{id}/start")
    public ApiResponse<Void> startProduction(
            @PathVariable Long id
    ) {

        workOrderService.startProduction(id);

        return ApiResponse.success("工单已开始生产", null);
    }

    /**
     * 取消工单
     */
    @PutMapping("/{id}/cancel")
    public ApiResponse<Void> cancel(
            @PathVariable Long id
    ) {

        workOrderService.cancel(id);

        return ApiResponse.success("工单已取消", null);
    }
}
