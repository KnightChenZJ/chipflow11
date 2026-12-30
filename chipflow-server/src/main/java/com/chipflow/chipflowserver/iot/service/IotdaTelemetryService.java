package com.chipflow.chipflowserver.iot.service;

import com.chipflow.chipflowserver.iot.mapper.EquipmentIotBindingMapper;
import com.chipflow.chipflowserver.iot.mapper.EquipmentTelemetryMapper;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class IotdaTelemetryService {

    private static final String SERVICE_ID = "EquipmentTelemetry";

    private final EquipmentIotBindingMapper bindingMapper;
    private final EquipmentTelemetryMapper telemetryMapper;

    @Transactional(rollbackFor = Exception.class)
    public void handle(JsonNode root) throws Exception {

        String resource = root.path("resource").asText();
        String event = root.path("event").asText();

        if (!"device.property".equals(resource)
                || !"report".equals(event)) {
            log.warn("收到非设备属性上报事件");
            return;
        }

        JsonNode notifyData = root.path("notify_data");
        JsonNode header = notifyData.path("header");
        JsonNode body = notifyData.path("body");

        String deviceId = header.path("device_id").asText();

        if (deviceId.isBlank()) {
            throw new IllegalArgumentException("推送数据缺少device_id");
        }

        Long equipmentId =
                bindingMapper.findEquipmentIdByDeviceId(deviceId);

        if (equipmentId == null) {
            log.warn("未找到绑定的ChipFlow设备，Device ID={}", deviceId);
            return;
        }

        JsonNode services = body.path("services");

        if (!services.isArray()) {
            throw new IllegalArgumentException("推送数据缺少services数组");
        }

        String requestId = root.path("request_id").asText("");

        for (JsonNode service : services) {

            String serviceId =
                    service.path("service_id").asText();

            if (!SERVICE_ID.equals(serviceId)) {
                log.warn("忽略未配置的设备服务：{}", serviceId);
                continue;
            }

            JsonNode properties = service.path("properties");

            if (!properties.isObject()) {
                throw new IllegalArgumentException("设备属性格式错误");
            }

            String propertiesJson = properties.toString();

            String eventTimeText =
                    service.path("event_time").asText("");

            if (eventTimeText.isBlank()) {
                eventTimeText =
                        root.path("event_time_ms").asText("");
            }

            LocalDateTime eventTime =
                    parseEventTime(eventTimeText);

            telemetryMapper.insert(
                    equipmentId,
                    deviceId,
                    serviceId,
                    propertiesJson,
                    eventTime
            );
        }

        bindingMapper.updateLastSeen(deviceId);

        log.info(
                "IoTDA设备数据接收成功，equipmentId={}, deviceId={}, requestId={}",
                equipmentId,
                deviceId,
                requestId
        );
    }

    private LocalDateTime parseEventTime(String value) {

        if (value == null || value.isBlank()) {
            return LocalDateTime.now(ZoneOffset.UTC);
        }

        try {
            return LocalDateTime.ofInstant(
                    Instant.parse(value),
                    ZoneOffset.UTC
            );
        } catch (Exception ignored) {
        }

        try {
            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'");

            return LocalDateTime.parse(value, formatter);

        } catch (Exception ignored) {
        }

        return LocalDateTime.now(ZoneOffset.UTC);
    }
}