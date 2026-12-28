
package com.chipflow.chipflowserver.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ProductionLine {

    private Long id;

    private String lineCode;

    private String lineName;

    private String workshop;

    private Integer capacityPerDay;

    private Integer status;

    private String description;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
