package com.chipflow.chipflowserver.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ProductionReport {
    private Long id;
    private String reportCode;
    private Long operationTaskId;
    private Long operatorId;
    private Long equipmentId;

    private Integer inputQty;
    private Integer completedQty;
    private Integer goodQty;
    private Integer defectQty;

    private String shiftCode;

    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private LocalDateTime reportedAt;
    private String remarks;

    private LocalDateTime createdAt;
}