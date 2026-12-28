
package com.chipflow.chipflowserver.dto;

import lombok.Data;

@Data
public class ProductionReportRequest {

    /**
     * 工序任务ID
     */
    private Long operationTaskId;

    /**
     * 本次投入数量
     */
    private Integer inputQty;

    /**
     * 本次完成数量
     */
    private Integer completedQty;

    /**
     * 本次合格数量
     */
    private Integer goodQty;

    /**
     * 本次不良数量
     */
    private Integer defectQty;

    /**
     * 班次
     */
    private String shiftCode;

    /**
     * 备注及异常说明
     */
    private String remarks;

    /**
     * 是否完成当前工序
     */
    private Boolean finished;
}
