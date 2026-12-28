
package com.chipflow.chipflowserver.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ProcessStepCreateDTO {

    @NotBlank(message = "工序编号不能为空")
    @Size(max = 50, message = "工序编号不能超过50个字符")
    private String stepCode;

    @NotBlank(message = "工序名称不能为空")
    @Size(max = 100, message = "工序名称不能超过100个字符")
    private String stepName;

    @NotNull(message = "工序顺序不能为空")
    @Positive(message = "工序顺序必须大于0")
    private Integer sequenceNo;

    @Size(max = 500, message = "工序描述不能超过500个字符")
    private String description;

    @Positive(message = "标准工时必须大于0")
    private Integer standardDurationMinutes;

    @Size(max = 50, message = "设备类型不能超过50个字符")
    private String requiredEquipmentType;

    @NotNull(message = "是否质量检测工序不能为空")
    @Min(value = 0, message = "质量检测标识只能为0或1")
    @Max(value = 1, message = "质量检测标识只能为0或1")
    private Integer isQualityCheckpoint;
}
