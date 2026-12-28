
package com.chipflow.chipflowserver.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProductionLot {

    private Long id;

    /**
     * 生产批次编号
     */
    private String lotCode;

    /**
     * 所属生产工单ID
     */
    private Long workOrderId;

    /**
     * 工单编号（JOIN查询字段，不是数据库字段）
     */
    private String workOrderCode;

    /**
     * 批次计划数量
     */
    private Integer plannedQty;

    /**
     * 实际投入数量
     */
    private Integer inputQty;

    /**
     * 完工数量
     */
    private Integer completedQty;

    /**
     * 合格数量
     */
    private Integer goodQty;

    /**
     * 不良数量
     */
    private Integer defectQty;

    /**
     * 批次状态：
     * CREATED：待生产
     * IN_PROGRESS：生产中
     * COMPLETED：已完工
     * HOLD：暂停
     */
    private String status;

    /**
     * 实际开始时间
     */
    private LocalDateTime startedAt;

    /**
     * 实际完成时间
     */
    private LocalDateTime completedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
