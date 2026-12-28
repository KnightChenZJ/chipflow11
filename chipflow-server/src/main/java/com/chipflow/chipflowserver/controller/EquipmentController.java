package com.chipflow.chipflowserver.controller;

import com.chipflow.chipflowserver.common.ApiResponse;
import com.chipflow.chipflowserver.entity.Equipment;
import com.chipflow.chipflowserver.service.EquipmentService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipments")
@RequiredArgsConstructor
public class EquipmentController {

    private final EquipmentService equipmentService;

    // 查询全部设备
    @GetMapping
    public ApiResponse<List<Equipment>> findAll() {
        return ApiResponse.success(equipmentService.findAll());
    }

    // 查询设备详情
    @GetMapping("/{id}")
    public ApiResponse<Equipment> findById(@PathVariable Long id) {
        return ApiResponse.success(equipmentService.findById(id));
    }

    // 新增设备
    @PostMapping
    public ApiResponse<Void> create(@RequestBody Equipment equipment) {
        equipmentService.create(equipment);
        return ApiResponse.success("设备新增成功", null);
    }

    // 修改设备
    @PutMapping("/{id}")
    public ApiResponse<Void> update(
            @PathVariable Long id,
            @RequestBody Equipment equipment) {
        equipmentService.update(id, equipment);
        return ApiResponse.success("设备修改成功", null);
    }

    // 删除设备
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        equipmentService.delete(id);
        return ApiResponse.success("设备删除成功", null);
    }
}