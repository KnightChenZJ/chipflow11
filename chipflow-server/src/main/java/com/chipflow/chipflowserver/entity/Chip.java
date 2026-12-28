package com.chipflow.chipflowserver.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Chip {
    private Long id;
    private String chipCode;
    private Long lotId;
    private String status;
    private Long currentStepId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}