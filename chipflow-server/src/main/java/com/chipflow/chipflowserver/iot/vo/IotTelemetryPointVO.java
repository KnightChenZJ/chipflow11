package com.chipflow.chipflowserver.iot.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class IotTelemetryPointVO {

    private Long id;

    private Long equipmentId;

    private BigDecimal temperature;

    private BigDecimal vibration;

    private Integer rpm;

    private String runningState;

    private Integer alarmCode;

    private LocalDateTime eventTime;

    private LocalDateTime receivedAt;
}