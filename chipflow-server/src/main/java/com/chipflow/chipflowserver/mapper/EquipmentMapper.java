
package com.chipflow.chipflowserver.mapper;

import com.chipflow.chipflowserver.entity.Equipment;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface EquipmentMapper {

    /**
     * 查询全部设备
     */
    @Select("""
        SELECT *
        FROM equipment
        ORDER BY id DESC
        """)
    List<Equipment> findAll();

    /**
     * 根据 ID 查询设备
     */
    @Select("""
        SELECT *
        FROM equipment
        WHERE id = #{id}
        """)
    Equipment findById(@Param("id") Long id);

    /**
     * 根据 ID 查询并锁定设备，防止并发分配
     */
    @Select("""
    SELECT *
    FROM equipment
    WHERE id = #{id}
    FOR UPDATE
    """)
    Equipment findByIdForUpdate(@Param("id") Long id);

    /**
     * 仅当设备处于空闲状态时，更新设备状态
     */
    @Update("""
    UPDATE equipment
    SET status = #{status}
    WHERE id = #{id}
      AND status = 'IDLE'
    """)
    int updateStatusIfIdle(
            @Param("id") Long id,
            @Param("status") String status
    );


    /**
     * 仅当设备处于指定状态时，才允许更新为目标状态
     */
    @Update("""
    UPDATE equipment
    SET status = #{newStatus}
    WHERE id = #{id}
      AND status = #{expectedStatus}
    """)
    int updateStatusIfCurrent(
            @Param("id") Long id,
            @Param("expectedStatus") String expectedStatus,
            @Param("newStatus") String newStatus
    );

    /**
     * 根据设备编号查询设备
     */
    @Select("""
        SELECT *
        FROM equipment
        WHERE equipment_code = #{equipmentCode}
        """)
    Equipment findByEquipmentCode(
            @Param("equipmentCode") String equipmentCode
    );

    /**
     * 新增设备
     */
    @Insert("""
        INSERT INTO equipment (
            equipment_code,
            equipment_name,
            equipment_type,
            manufacturer,
            model,
            production_line_id,
            status,
            last_maintenance_at
        ) VALUES (
            #{equipmentCode},
            #{equipmentName},
            #{equipmentType},
            #{manufacturer},
            #{model},
            #{productionLineId},
            #{status},
            #{lastMaintenanceAt}
        )
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Equipment equipment);

    /**
     * 修改设备
     */
    @Update("""
        UPDATE equipment
        SET
            equipment_name = #{equipmentName},
            equipment_type = #{equipmentType},
            manufacturer = #{manufacturer},
            model = #{model},
            production_line_id = #{productionLineId},
            status = #{status},
            last_maintenance_at = #{lastMaintenanceAt}
        WHERE id = #{id}
        """)
    int update(Equipment equipment);


    /**
     * 检查设备是否被工序任务使用
     */
    @Select("""
    SELECT COUNT(*)
    FROM operation_task
    WHERE equipment_id = #{equipmentId}
    """)
    int countByEquipmentId(
            @Param("equipmentId") Long equipmentId
    );


    /**
     * 删除设备
     */
    @Delete("""
        DELETE FROM equipment
        WHERE id = #{id}
        """)
    int deleteById(@Param("id") Long id);

}
