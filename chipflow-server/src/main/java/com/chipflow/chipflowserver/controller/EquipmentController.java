
package com.chipflow.chipflowserver.controller;

import com.chipflow.chipflowserver.common.ApiResponse;
import com.chipflow.chipflowserver.dto.StartMaintenanceRequest;
import com.chipflow.chipflowserver.dto.CompleteMaintenanceRequest;
import com.chipflow.chipflowserver.entity.Equipment;
import com.chipflow.chipflowserver.entity.EquipmentMaintenance;
import com.chipflow.chipflowserver.service.EquipmentService;
import com.chipflow.chipflowserver.vo.LoginUserVO;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.chipflow.chipflowserver.controller.AuthController.LOGIN_USER;

import com.chipflow.chipflowserver.dto.EquipmentCreateRequest;
import com.chipflow.chipflowserver.vo.EquipmentCreateResultVO;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/equipments")
@RequiredArgsConstructor
public class EquipmentController {

    private final EquipmentService equipmentService;

    // ==================== 设备基础管理 ====================

    /**
     * 查询全部设备
     */
    @GetMapping
    public ApiResponse<List<Equipment>> findAll() {
        return ApiResponse.success(equipmentService.findAll());
    }

    /**
     * 查询设备详情
     */
    @GetMapping("/{id}")
    public ApiResponse<Equipment> findById(@PathVariable Long id) {
        return ApiResponse.success(equipmentService.findById(id));
    }

    /**
     * 新增设备
     */
    @PostMapping
    public ApiResponse<EquipmentCreateResultVO> create(
            @Valid @RequestBody EquipmentCreateRequest request
    ) {

        return ApiResponse.success(
                "设备新增成功",
                equipmentService.create(request)
        );
    }


    /**
     * 删除设备
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        equipmentService.delete(id);
        return ApiResponse.success("设备删除成功", null);
    }

    // ==================== 设备维护管理 ====================

    /**
     * 发起设备维护
     */
    @PostMapping("/{id}/maintenance")
    public ApiResponse<Void> startMaintenance(
            @PathVariable Long id,
            @RequestBody StartMaintenanceRequest request,
            HttpSession session) {

        LoginUserVO user =
                (LoginUserVO) session.getAttribute(LOGIN_USER);

        if (user == null) {
            throw new IllegalArgumentException("请先登录");
        }

        if (request == null) {
            throw new IllegalArgumentException("维护信息不能为空");
        }

        equipmentService.startMaintenance(
                id,
                request.getMaintenanceType(),
                request.getMaintenanceReason(),
                request.getMaintenanceContent(),
                user.getId()
        );

        return ApiResponse.success("设备维护已开始", null);
    }

    /**
     * 完成设备维护
     */
    @PostMapping("/{id}/maintenance/complete")
    public ApiResponse<Void> completeMaintenance(
            @PathVariable Long id,
            @RequestBody CompleteMaintenanceRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("维护结果不能为空");
        }

        equipmentService.completeMaintenance(
                id,
                request.getMaintenanceResult()
        );

        return ApiResponse.success("设备维护完成，设备已恢复闲置状态", null);
    }

    /**
     * 查询设备维护历史
     */
    @GetMapping("/{id}/maintenance-records")
    public ApiResponse<List<EquipmentMaintenance>> findMaintenanceRecords(
            @PathVariable Long id) {

        return ApiResponse.success(
                equipmentService.findMaintenanceRecords(id)
        );
    }

    // ==================== 设备停用与恢复 ====================

    /**
     * 停用设备
     */
    @PostMapping("/{id}/disable")
    public ApiResponse<Void> disable(@PathVariable Long id) {

        equipmentService.disable(id);

        return ApiResponse.success("设备已停用", null);
    }

    /**
     * 恢复设备
     */
    @PostMapping("/{id}/restore")
    public ApiResponse<Void> restore(@PathVariable Long id) {

        equipmentService.restore(id);

        return ApiResponse.success("设备已恢复使用", null);
    }
}
