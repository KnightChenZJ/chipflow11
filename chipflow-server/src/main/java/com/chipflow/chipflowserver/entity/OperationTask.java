package com.chipflow.chipflowserver.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class OperationTask {
    private Long id;
    private String taskCode;
    private Long lotId;
    private Long roundId;
    private Long processStepId;
    private String stepName;
    private Integer sequenceNo;
    private Long equipmentId;

    private Integer plannedQty;
    private Integer inputQty;
    private Integer completedQty;
    private Integer goodQty;
    private Integer defectQty;

    private String status;

    private LocalDateTime plannedStartAt;
    private LocalDateTime plannedEndAt;
    private LocalDateTime actualStartAt;
    private LocalDateTime actualEndAt;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}