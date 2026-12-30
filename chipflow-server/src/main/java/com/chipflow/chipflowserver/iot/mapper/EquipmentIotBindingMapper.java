package com.chipflow.chipflowserver.iot.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface EquipmentIotBindingMapper {

    @Select("""
        SELECT equipment_id
        FROM equipment_iot_binding
        WHERE iot_device_id = #{deviceId}
        """)
    Long findEquipmentIdByDeviceId(
            @Param("deviceId") String deviceId
    );

    @Update("""
        UPDATE equipment_iot_binding
        SET online_status = 'ONLINE',
            last_seen_at = CURRENT_TIMESTAMP(3)
        WHERE iot_device_id = #{deviceId}
        """)
    int updateLastSeen(
            @Param("deviceId") String deviceId
    );

    @Insert("""
    INSERT INTO equipment_iot_binding (
        equipment_id,
        iot_product_id,
        iot_device_id,
        iot_node_id,
        online_status
    ) VALUES (
        #{equipmentId},
        #{productId},
        #{deviceId},
        #{nodeId},
        'UNKNOWN'
    )
    """)
    int insertBinding(
            @Param("equipmentId") Long equipmentId,
            @Param("productId") String productId,
            @Param("deviceId") String deviceId,
            @Param("nodeId") String nodeId
    );
}
