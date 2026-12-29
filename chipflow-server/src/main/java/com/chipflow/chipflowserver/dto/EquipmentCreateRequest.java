package com.chipflow.chipflowserver.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class EquipmentCreateRequest {

    @NotBlank(message = "设备编号不能为空")
    @Size(max = 50, message = "设备编号不能超过50个字符")
    private String equipmentCode;

    @NotBlank(message = "设备名称不能为空")
    @Size(max = 100, message = "设备名称不能超过100个字符")
    private String equipmentName;

    @Size(max = 50, message = "设备类型不能超过50个字符")
    private String equipmentType;

    @Size(max = 100, message = "生产厂家不能超过100个字符")
    private String manufacturer;

    @Size(max = 100, message = "设备型号不能超过100个字符")
    private String model;

    private Long productionLineId;

    private Boolean registerIotda = false;
}