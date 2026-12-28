
package com.chipflow.chipflowserver.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class ProductionLotCreateDTO {

    /**
     * 所属生产工单ID
     */
    @NotNull(message = "请选择生产工单")
    private Long workOrderId;

    /**
     * 批次计划数量
     */
    @NotNull(message = "请输入批次计划数量")
    @Positive(message = "批次计划数量必须大于0")
    private Integer plannedQty;

}
