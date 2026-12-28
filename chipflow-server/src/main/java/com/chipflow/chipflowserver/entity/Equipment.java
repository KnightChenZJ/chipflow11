package com.chipflow.chipflowserver.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Equipment {
    private Long id;
    private String equipmentCode;
    private String equipmentName;
    private String equipmentType;
    private String manufacturer;
    private String model;
    private Long productionLineId;
    private String status;
    private LocalDateTime lastMaintenanceAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}