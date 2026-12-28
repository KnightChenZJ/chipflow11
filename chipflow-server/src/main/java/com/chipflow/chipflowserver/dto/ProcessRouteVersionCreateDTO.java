
package com.chipflow.chipflowserver.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProcessRouteVersionCreateDTO {

    @NotBlank(message = "版本号不能为空")
    @Size(max = 20, message = "版本号不能超过20个字符")
    private String versionNo;

    @Size(max = 500, message = "描述不能超过500个字符")
    private String description;

    private LocalDateTime effectiveFrom;

    private LocalDateTime effectiveTo;
}
