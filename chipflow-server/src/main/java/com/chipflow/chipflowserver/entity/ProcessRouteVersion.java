
package com.chipflow.chipflowserver.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ProcessRouteVersion {

    private Long id;

    private Long routeId;

    private String versionNo;

    /**
     * DRAFT：草稿
     * RELEASED：已发布
     * OBSOLETE：已废弃
     */
    private String status;

    private LocalDateTime effectiveFrom;

    private LocalDateTime effectiveTo;

    private LocalDateTime releasedAt;

    private String description;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
