package com.chipflow.chipflowserver.vo;

import lombok.Data;

@Data
public class EquipmentCreateResultVO {

    private Long equipmentId;

    private String equipmentCode;

    private Boolean iotdaRegistered;

    private String productId;

    private String deviceId;

    private String nodeId;

    private String deviceSecret;
}