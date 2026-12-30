package com.chipflow.chipflowserver.iot.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

@Mapper
public interface EquipmentTelemetryMapper {

    @Insert("""
        INSERT INTO equipment_telemetry (
            equipment_id,
            iot_device_id,
            service_id,
            properties,
            event_time
        ) VALUES (
            #{equipmentId},
            #{deviceId},
            #{serviceId},
            CAST(#{propertiesJson} AS JSON),
            #{eventTime}
        )
        """)
    int insert(
            @Param("equipmentId") Long equipmentId,
            @Param("deviceId") String deviceId,
            @Param("serviceId") String serviceId,
            @Param("propertiesJson") String propertiesJson,
            @Param("eventTime") LocalDateTime eventTime
    );
}
