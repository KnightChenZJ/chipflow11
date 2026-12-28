
package com.chipflow.chipflowserver.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ProductionRound {

    private Long id;

    /**
     * 所属生产批次ID
     */
    private Long lotId;

    /**
     * 轮次编号：1、2、3……
     */
    private Integer roundNo;

    /**
     * PENDING、IN_PROGRESS、COMPLETED
     */
    private String status;

    /**
     * 本轮计划数量
     */
    private Integer plannedQty;

    /**
     * 本轮首道工序投入数量
     */
    private Integer inputQty;

    /**
     * 本轮末道工序完成数量
     */
    private Integer completedQty;

    /**
     * 本轮末道工序合格数量
     */
    private Integer goodQty;

    /**
     * 本轮所有工序不良数量累计
     */
    private Integer defectQty;

    private LocalDateTime startedAt;

    private LocalDateTime completedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
