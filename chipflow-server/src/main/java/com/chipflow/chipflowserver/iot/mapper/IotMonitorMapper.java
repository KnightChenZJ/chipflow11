package com.chipflow.chipflowserver.iot.mapper;

import com.chipflow.chipflowserver.iot.vo.IotEquipmentMonitorVO;
import com.chipflow.chipflowserver.iot.vo.IotMonitorOverviewVO;
import com.chipflow.chipflowserver.iot.vo.IotTelemetryPointVO;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface IotMonitorMapper {

    /**
     * 查询物联网监控总览统计
     */
    @Select("""
        SELECT
            COUNT(*) AS totalDevices,

            COALESCE(SUM(
                CASE
                    WHEN b.last_seen_at IS NOT NULL
                     AND b.last_seen_at >= DATE_SUB(NOW(3), INTERVAL 30 SECOND)
                    THEN 1 ELSE 0
                END
            ), 0) AS onlineDevices,

            COALESCE(SUM(
                CASE
                    WHEN b.last_seen_at IS NULL
                      OR b.last_seen_at < DATE_SUB(NOW(3), INTERVAL 30 SECOND)
                    THEN 1 ELSE 0
                END
            ), 0) AS offlineDevices,

            COALESCE(SUM(
                CASE
                    WHEN JSON_UNQUOTE(
                        JSON_EXTRACT(t.properties, '$.runningState')
                    ) = 'RUNNING'
                    THEN 1 ELSE 0
                END
            ), 0) AS runningDevices,

            COALESCE(SUM(
                CASE
                    WHEN COALESCE(
                        CAST(
                            JSON_UNQUOTE(
                                JSON_EXTRACT(t.properties, '$.alarmCode')
                            ) AS SIGNED
                        ), 0
                    ) > 0
                    OR JSON_UNQUOTE(
                        JSON_EXTRACT(t.properties, '$.runningState')
                    ) = 'FAULT'
                    THEN 1 ELSE 0
                END
            ), 0) AS alarmDevices

        FROM equipment_iot_binding b

        LEFT JOIN equipment_telemetry t
            ON t.id = (
                SELECT t2.id
                FROM equipment_telemetry t2
                WHERE t2.equipment_id = b.equipment_id
                ORDER BY t2.received_at DESC, t2.id DESC
                LIMIT 1
            )
        """)
    IotMonitorOverviewVO findOverview();


    /**
     * 查询所有已接入 IoTDA 的设备及其最新遥测数据
     */
    @Select("""
        SELECT
            e.id AS equipmentId,
            e.equipment_code AS equipmentCode,
            e.equipment_name AS equipmentName,
            e.equipment_type AS equipmentType,
            e.status AS businessStatus,

            b.iot_device_id AS iotDeviceId,
            b.iot_node_id AS iotNodeId,

            CASE
                WHEN b.last_seen_at IS NOT NULL
                 AND b.last_seen_at >= DATE_SUB(NOW(3), INTERVAL 30 SECOND)
                THEN 'ONLINE'
                ELSE 'OFFLINE'
            END AS iotStatus,

            b.last_seen_at AS lastSeenAt,

            CAST(
                JSON_UNQUOTE(
                    JSON_EXTRACT(t.properties, '$.temperature')
                ) AS DECIMAL(10, 2)
            ) AS temperature,

            CAST(
                JSON_UNQUOTE(
                    JSON_EXTRACT(t.properties, '$.vibration')
                ) AS DECIMAL(10, 2)
            ) AS vibration,

            CAST(
                JSON_UNQUOTE(
                    JSON_EXTRACT(t.properties, '$.rpm')
                ) AS SIGNED
            ) AS rpm,

            JSON_UNQUOTE(
                JSON_EXTRACT(t.properties, '$.runningState')
            ) AS runningState,

            CAST(
                JSON_UNQUOTE(
                    JSON_EXTRACT(t.properties, '$.alarmCode')
                ) AS SIGNED
            ) AS alarmCode,

            t.event_time AS eventTime,
            t.received_at AS receivedAt

        FROM equipment_iot_binding b

        JOIN equipment e
            ON e.id = b.equipment_id

        LEFT JOIN equipment_telemetry t
            ON t.id = (
                SELECT t2.id
                FROM equipment_telemetry t2
                WHERE t2.equipment_id = b.equipment_id
                ORDER BY t2.received_at DESC, t2.id DESC
                LIMIT 1
            )

        ORDER BY b.last_seen_at DESC, e.id DESC
        """)
    List<IotEquipmentMonitorVO> findEquipments();


    /**
     * 根据 ChipFlow 设备 ID 查询最新遥测数据
     */
    @Select("""
        SELECT
            e.id AS equipmentId,
            e.equipment_code AS equipmentCode,
            e.equipment_name AS equipmentName,
            e.equipment_type AS equipmentType,
            e.status AS businessStatus,

            b.iot_device_id AS iotDeviceId,
            b.iot_node_id AS iotNodeId,

            CASE
                WHEN b.last_seen_at IS NOT NULL
                 AND b.last_seen_at >= DATE_SUB(NOW(3), INTERVAL 30 SECOND)
                THEN 'ONLINE'
                ELSE 'OFFLINE'
            END AS iotStatus,

            b.last_seen_at AS lastSeenAt,

            CAST(
                JSON_UNQUOTE(
                    JSON_EXTRACT(t.properties, '$.temperature')
                ) AS DECIMAL(10, 2)
            ) AS temperature,

            CAST(
                JSON_UNQUOTE(
                    JSON_EXTRACT(t.properties, '$.vibration')
                ) AS DECIMAL(10, 2)
            ) AS vibration,

            CAST(
                JSON_UNQUOTE(
                    JSON_EXTRACT(t.properties, '$.rpm')
                ) AS SIGNED
            ) AS rpm,

            JSON_UNQUOTE(
                JSON_EXTRACT(t.properties, '$.runningState')
            ) AS runningState,

            CAST(
                JSON_UNQUOTE(
                    JSON_EXTRACT(t.properties, '$.alarmCode')
                ) AS SIGNED
            ) AS alarmCode,

            t.event_time AS eventTime,
            t.received_at AS receivedAt

        FROM equipment_iot_binding b

        JOIN equipment e
            ON e.id = b.equipment_id

        LEFT JOIN equipment_telemetry t
            ON t.id = (
                SELECT t2.id
                FROM equipment_telemetry t2
                WHERE t2.equipment_id = b.equipment_id
                ORDER BY t2.received_at DESC, t2.id DESC
                LIMIT 1
            )

        WHERE e.id = #{equipmentId}
        """)
    IotEquipmentMonitorVO findLatestByEquipmentId(
            @Param("equipmentId") Long equipmentId
    );


    /**
     * 查询指定设备的历史遥测数据
     */
    @Select("""
        SELECT
            id,
            equipment_id AS equipmentId,

            CAST(
                JSON_UNQUOTE(
                    JSON_EXTRACT(properties, '$.temperature')
                ) AS DECIMAL(10, 2)
            ) AS temperature,

            CAST(
                JSON_UNQUOTE(
                    JSON_EXTRACT(properties, '$.vibration')
                ) AS DECIMAL(10, 2)
            ) AS vibration,

            CAST(
                JSON_UNQUOTE(
                    JSON_EXTRACT(properties, '$.rpm')
                ) AS SIGNED
            ) AS rpm,

            JSON_UNQUOTE(
                JSON_EXTRACT(properties, '$.runningState')
            ) AS runningState,

            CAST(
                JSON_UNQUOTE(
                    JSON_EXTRACT(properties, '$.alarmCode')
                ) AS SIGNED
            ) AS alarmCode,

            event_time AS eventTime,
            received_at AS receivedAt

        FROM equipment_telemetry

        WHERE equipment_id = #{equipmentId}

        ORDER BY received_at DESC, id DESC

        LIMIT #{limit}
        """)
    List<IotTelemetryPointVO> findHistory(
            @Param("equipmentId") Long equipmentId,
            @Param("limit") Integer limit
    );


    /**
     * 查询当前处于故障状态的设备
     *
     * 每台设备只检查最新一条遥测数据，
     * 避免同一故障持续上报时重复显示大量告警。
     */
    @Select("""
        SELECT
            e.id AS equipmentId,
            e.equipment_code AS equipmentCode,
            e.equipment_name AS equipmentName,
            e.equipment_type AS equipmentType,
            e.status AS businessStatus,

            b.iot_device_id AS iotDeviceId,
            b.iot_node_id AS iotNodeId,

            CASE
                WHEN b.last_seen_at IS NOT NULL
                 AND b.last_seen_at >= DATE_SUB(NOW(3), INTERVAL 30 SECOND)
                THEN 'ONLINE'
                ELSE 'OFFLINE'
            END AS iotStatus,

            b.last_seen_at AS lastSeenAt,

            CAST(
                JSON_UNQUOTE(
                    JSON_EXTRACT(t.properties, '$.temperature')
                ) AS DECIMAL(10, 2)
            ) AS temperature,

            CAST(
                JSON_UNQUOTE(
                    JSON_EXTRACT(t.properties, '$.vibration')
                ) AS DECIMAL(10, 2)
            ) AS vibration,

            CAST(
                JSON_UNQUOTE(
                    JSON_EXTRACT(t.properties, '$.rpm')
                ) AS SIGNED
            ) AS rpm,

            JSON_UNQUOTE(
                JSON_EXTRACT(t.properties, '$.runningState')
            ) AS runningState,

            CAST(
                JSON_UNQUOTE(
                    JSON_EXTRACT(t.properties, '$.alarmCode')
                ) AS SIGNED
            ) AS alarmCode,

            t.event_time AS eventTime,
            t.received_at AS receivedAt

        FROM equipment_iot_binding b

        JOIN equipment e
            ON e.id = b.equipment_id

        JOIN equipment_telemetry t
            ON t.id = (
                SELECT t2.id
                FROM equipment_telemetry t2
                WHERE t2.equipment_id = b.equipment_id
                ORDER BY t2.received_at DESC, t2.id DESC
                LIMIT 1
            )

        WHERE
            COALESCE(
                CAST(
                    JSON_UNQUOTE(
                        JSON_EXTRACT(t.properties, '$.alarmCode')
                    ) AS SIGNED
                ), 0
            ) > 0

            OR JSON_UNQUOTE(
                JSON_EXTRACT(t.properties, '$.runningState')
            ) = 'FAULT'

        ORDER BY t.received_at DESC

        LIMIT #{limit}
        """)
    List<IotEquipmentMonitorVO> findCurrentAlarms(
            @Param("limit") Integer limit
    );
}