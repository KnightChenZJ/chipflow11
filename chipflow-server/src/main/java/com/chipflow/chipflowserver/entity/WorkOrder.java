
package com.chipflow.chipflowserver.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class WorkOrder {

    private Long id;

    private Long routeId;

    private String orderCode;

    private Long productId;
    private String productName;

    private Long routeVersionId;
    private String routeName;
    private String versionNo;

    private Long productionLineId;
    private String productionLineName;

    private Integer plannedQty;
    private Integer inputQty;
    private Integer completedQty;
    private Integer goodQty;
    private Integer defectQty;

    /**
     * 所属批次的超产良品数量之和
     */
    private Integer overproductionQty;



    private LocalDateTime plannedStartAt;
    private LocalDateTime plannedEndAt;

    private LocalDateTime actualStartAt;
    private LocalDateTime actualEndAt;

    private String status;
    private String description;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
