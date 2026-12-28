package com.chipflow.chipflowserver.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProductCreateDTO {

    @NotBlank(message = "产品编号不能为空")
    @Size(max = 50, message = "产品编号不能超过50个字符")
    private String productCode;

    @NotBlank(message = "产品名称不能为空")
    @Size(max = 100, message = "产品名称不能超过100个字符")
    private String productName;

    @Size(max = 50, message = "产品类型不能超过50个字符")
    private String productType;

    @Size(max = 255, message = "产品规格不能超过255个字符")
    private String specification;

    @Size(max = 20, message = "计量单位不能超过20个字符")
    private String unit;

    private String description;
}