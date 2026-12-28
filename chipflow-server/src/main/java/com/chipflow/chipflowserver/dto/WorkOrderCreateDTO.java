
package com.chipflow.chipflowserver.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WorkOrderCreateDTO {

    @NotNull(message = "请选择产品")
    private Long productId;

    @NotNull(message = "请选择工艺路线版本")
    private Long routeVersionId;

    @NotNull(message = "请选择生产线")
    private Long productionLineId;

    @NotNull(message = "请输入计划生产数量")
    @Positive(message = "计划生产数量必须大于0")
    private Integer plannedQty;

    @NotNull(message = "请选择计划开始时间")
    @NotNull(message = "计划开始时间不能为空")
    private LocalDateTime plannedStartAt;

    private LocalDateTime plannedEndAt;

    @Size(max = 500, message = "工单描述不能超过500个字符")
    private String description;
}
