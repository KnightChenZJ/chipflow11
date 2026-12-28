package com.chipflow.chipflowserver.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProcessRouteCreateDTO {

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
}