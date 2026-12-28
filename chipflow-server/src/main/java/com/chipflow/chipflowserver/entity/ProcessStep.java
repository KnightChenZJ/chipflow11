
package com.chipflow.chipflowserver.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ProcessStep {

    private Long id;

    private Long routeVersionId;

    private String stepCode;

    private String stepName;

    private Integer sequenceNo;

    private String description;

    private Integer standardDurationMinutes;

    private String requiredEquipmentType;

    /**
     * 1：质量检测工序
     * 0：普通工序
     */
    private Integer isQualityCheckpoint;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
