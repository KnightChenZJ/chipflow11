package com.chipflow.chipflowserver.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ChipProcess {
    private Long id;
    private Long chipId;
    private Long operationTaskId;
    private Long productionReportId;
    private Long processStepId;
    private Long equipmentId;
    private Long operatorId;

    private String result;

    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private LocalDateTime processedAt;

    // 对应数据库 JSON 字段
    private String processParameters;

    private String remarks;
}