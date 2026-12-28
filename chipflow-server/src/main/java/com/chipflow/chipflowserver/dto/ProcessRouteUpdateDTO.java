package com.chipflow.chipflowserver.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ProcessRouteUpdateDTO {

    @NotBlank(message = "工艺路线编号不能为空")
    @Size(max = 50, message = "工艺路线编号不能超过50个字符")
    private String routeCode;

    @NotBlank(message = "工艺路线名称不能为空")
    @Size(max = 100, message = "工艺路线名称不能超过100个字符")
    private String routeName;

    @NotNull(message = "必须选择关联产品")
    @Positive(message = "产品ID必须大于0")
    private Long productId;

    @Size(max = 500, message = "描述不能超过500个字符")
    private String description;

    @NotNull(message = "工艺路线状态不能为空")
    @Min(value = 0, message = "状态只能为0或1")
    @Max(value = 1, message = "状态只能为0或1")
    private Integer status;
}