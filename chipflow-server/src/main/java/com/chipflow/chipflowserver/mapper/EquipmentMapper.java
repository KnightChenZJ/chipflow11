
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
     * 根据 ID 查询并锁定设备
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
     * 查询设备关联的未完成工序任务数量
     *
     * PENDING：待执行
     * READY：可执行
     * IN_PROGRESS：执行中
     * HOLD：暂停
     */
    @Select("""
        SELECT COUNT(*)
        FROM operation_task
        WHERE equipment_id = #{equipmentId}
          AND status IN (
              'PENDING',
              'READY',
              'IN_PROGRESS',
              'HOLD'
          )
        """)
    int countUnfinishedTasksByEquipmentId(
            @Param("equipmentId") Long equipmentId
    );

    /**
     * 检查设备是否被工序任务使用（包含历史任务）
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
     * 完成设备维护：
     * 1. 将 MAINTENANCE 状态恢复为 IDLE
     * 2. 自动更新最近维护时间
     *
     * 只有设备仍处于维护状态时才能执行
     */
    @Update("""
        UPDATE equipment
        SET status = 'IDLE',
            last_maintenance_at = CURRENT_TIMESTAMP
        WHERE id = #{id}
          AND status = 'MAINTENANCE'
        """)
    int completeMaintenanceStatus(@Param("id") Long id);

    /**
     * 删除设备
     */
    @Delete("""
        DELETE FROM equipment
        WHERE id = #{id}
        """)
    int deleteById(@Param("id") Long id);
}
