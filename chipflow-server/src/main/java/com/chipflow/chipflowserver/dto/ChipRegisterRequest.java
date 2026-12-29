package com.chipflow.chipflowserver.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.List;

@Data
public class ChipRegisterRequest {
    @NotNull(message = "请选择生产批次")
    private Long lotId;

    @NotEmpty(message = "请填写芯片编码")
    @Size(max = 500, message = "每次最多登记500颗芯片")
    private List<@NotBlank(message = "芯片编码不能为空") @Size(max = 100, message = "芯片编码不能超过100个字符") String> chipCodes;
}
