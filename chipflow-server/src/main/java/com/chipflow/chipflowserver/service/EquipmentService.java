package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.dto.EquipmentCreateRequest;
import com.chipflow.chipflowserver.vo.EquipmentCreateResultVO;
import com.chipflow.chipflowserver.entity.Equipment;
import com.chipflow.chipflowserver.entity.EquipmentMaintenance;


import java.util.List;

public interface EquipmentService {

    /**
     * 查询全部设备
     */
    List<Equipment> findAll();

    /**
     * 根据 ID 查询设备
     */
    Equipment findById(Long id);

    /**
     * 新增设备
     */
    void create(Equipment equipment);

    EquipmentCreateResultVO create(EquipmentCreateRequest request);



    /**
     * 删除设备
     */
    void delete(Long id);

    /**
     * 发起设备维护
     */
    void startMaintenance(
            Long equipmentId,
            String maintenanceType,
            String maintenanceReason,
            String maintenanceContent,
            Long maintenanceBy
    );

    /**
     * 完成设备维护
     */
    void completeMaintenance(
            Long equipmentId,
            String maintenanceResult
    );

    /**
     * 查询设备维护历史
     */
    List<EquipmentMaintenance> findMaintenanceRecords(Long equipmentId);

    /**
     * 停用设备
     */
    void disable(Long equipmentId);

    /**
     * 恢复设备
     */
    void restore(Long equipmentId);
}