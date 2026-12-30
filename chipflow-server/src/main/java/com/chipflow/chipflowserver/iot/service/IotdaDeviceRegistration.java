package com.chipflow.chipflowserver.iot.service;

public record IotdaDeviceRegistration(
        String productId,
        String deviceId,
        String nodeId,
        String deviceSecret
) {
}