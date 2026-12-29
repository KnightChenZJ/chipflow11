package com.chipflow.chipflowserver.iot.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class IotEquipmentMonitorVO {

    private Long equipmentId;

    private String equipmentCode;

    private String equipmentName;

    private String equipmentType;

    private String businessStatus;

    private String iotDeviceId;

    private String iotNodeId;

    private String iotStatus;

    private LocalDateTime lastSeenAt;

    private BigDecimal temperature;

    private BigDecimal vibration;

    private Integer rpm;

    private String runningState;

    private Integer alarmCode;

    private LocalDateTime eventTime;

    private LocalDateTime receivedAt;
}