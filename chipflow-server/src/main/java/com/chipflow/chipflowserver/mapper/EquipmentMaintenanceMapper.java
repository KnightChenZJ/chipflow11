package com.chipflow.chipflowserver.mapper;

import com.chipflow.chipflowserver.entity.EquipmentMaintenance;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface EquipmentMaintenanceMapper {

    /**
     * 新增维护记录
     */
    @Insert("""
        INSERT INTO equipment_maintenance (
            equipment_id,
            maintenance_type,
            maintenance_reason,
            maintenance_content,
            maintenance_by,
            status
        ) VALUES (
            #{equipmentId},
            #{maintenanceType},
            #{maintenanceReason},
            #{maintenanceContent},
            #{maintenanceBy},
            'IN_PROGRESS'
        )
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(EquipmentMaintenance maintenance);

    /**
     * 查询设备当前未完成的维护记录
     */
    @Select("""
        SELECT *
        FROM equipment_maintenance
        WHERE equipment_id = #{equipmentId}
          AND status = 'IN_PROGRESS'
        ORDER BY started_at DESC
        LIMIT 1
        """)
    EquipmentMaintenance findInProgressByEquipmentId(
            @Param("equipmentId") Long equipmentId
    );

    /**
     * 查询设备全部维护历史
     */
    @Select("""
        SELECT *
        FROM equipment_maintenance
        WHERE equipment_id = #{equipmentId}
        ORDER BY started_at DESC, id DESC
        """)
    List<EquipmentMaintenance> findByEquipmentId(
            @Param("equipmentId") Long equipmentId
    );

    /**
     * 完成维护记录
     */
    @Update("""
        UPDATE equipment_maintenance
        SET
            maintenance_result = #{maintenanceResult},
            completed_at = CURRENT_TIMESTAMP,
            status = 'COMPLETED'
        WHERE id = #{id}
          AND status = 'IN_PROGRESS'
        """)
    int complete(
            @Param("id") Long id,
            @Param("maintenanceResult") String maintenanceResult
    );
}