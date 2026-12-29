package com.chipflow.chipflowserver.iot.vo;

import lombok.Data;

@Data
public class IotMonitorOverviewVO {

    private Long totalDevices;

    private Long onlineDevices;

    private Long offlineDevices;

    private Long runningDevices;

    private Long alarmDevices;
}