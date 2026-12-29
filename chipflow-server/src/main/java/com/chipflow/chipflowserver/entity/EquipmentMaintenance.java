package com.chipflow.chipflowserver.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EquipmentMaintenance {

    private Long id;

    /**
     * 设备ID
     */
    private Long equipmentId;

    /**
     * 维护类型
     */
    private String maintenanceType;

    /**
     * 维护原因
     */
    private String maintenanceReason;

    /**
     * 维护内容
     */
    private String maintenanceContent;

    /**
     * 维护结果
     */
    private String maintenanceResult;

    /**
     * 维护人员ID
     */
    private Long maintenanceBy;

    /**
     * 维护开始时间
     */
    private LocalDateTime startedAt;

    /**
     * 维护完成时间
     */
    private LocalDateTime completedAt;

    /**
     * 维护状态：IN_PROGRESS / COMPLETED
     */
    private String status;

    private LocalDateTime createdAt;
}