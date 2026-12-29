package com.chipflow.chipflowserver.mapper;

import com.chipflow.chipflowserver.entity.ChipView;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

@Mapper
public interface ChipMapper {
    String JOIN = """
        FROM chip c
        JOIN production_lot l ON l.id = c.lot_id
        JOIN work_order w ON w.id = l.work_order_id
        JOIN product p ON p.id = w.product_id
        """;
    String SELECT = """
        SELECT c.*, l.lot_code, w.id AS work_order_id,
               w.order_code AS work_order_code, p.product_name
        """;
    String FILTER = """
        WHERE (#{keyword} = '' OR c.chip_code LIKE CONCAT('%', #{keyword}, '%')
            OR l.lot_code LIKE CONCAT('%', #{keyword}, '%')
            OR w.order_code LIKE CONCAT('%', #{keyword}, '%'))
        """;
    @Select(SELECT + JOIN + FILTER + " ORDER BY c.id DESC LIMIT #{limit} OFFSET #{offset}")
    List<ChipView> search(@Param("keyword") String keyword, @Param("limit") int limit, @Param("offset") long offset);

    @Select("SELECT COUNT(*) " + JOIN + FILTER)
    long count(@Param("keyword") String keyword);

    @Select(SELECT + JOIN + " WHERE c.id = #{id}")
    ChipView findById(@Param("id") Long id);

    @Insert("INSERT INTO chip (chip_code, lot_id, status) VALUES (#{code}, #{lotId}, 'CREATED')")
    int insert(@Param("code") String code, @Param("lotId") Long lotId);

    @Select("SELECT * FROM chip WHERE chip_code = #{code}")
    com.chipflow.chipflowserver.entity.Chip findByCode(@Param("code") String code);

    @Select("SELECT COUNT(*) FROM chip WHERE lot_id = #{lotId}")
    int countByLot(@Param("lotId") Long lotId);

    @Select("SELECT COUNT(*) FROM chip_process WHERE chip_id = #{chipId} AND operation_task_id = #{taskId} AND result = 'PASS'")
    int hasPass(@Param("chipId") Long chipId, @Param("taskId") Long taskId);

    @Select("SELECT COUNT(*) FROM chip_process WHERE chip_id = #{chipId} AND operation_task_id = #{taskId}")
    int hasProcess(@Param("chipId") Long chipId, @Param("taskId") Long taskId);

    @Select("SELECT COUNT(*) FROM chip_process WHERE chip_id = #{chipId}")
    int countProcesses(@Param("chipId") Long chipId);

    @Select("SELECT COUNT(*) FROM chip_process WHERE operation_task_id = #{taskId}")
    int countTaskProcesses(@Param("taskId") Long taskId);

    @Insert("""
        INSERT INTO chip_process (chip_id, operation_task_id, production_report_id,
            process_step_id, equipment_id, operator_id, result, started_at,
            completed_at, remarks)
        VALUES (#{chipId}, #{taskId}, #{reportId}, #{stepId}, #{equipmentId},
            #{operatorId}, #{result}, #{startedAt}, NOW(), #{remarks})
        """)
    int insertProcess(@Param("chipId") Long chipId, @Param("taskId") Long taskId,
        @Param("reportId") Long reportId, @Param("stepId") Long stepId,
        @Param("equipmentId") Long equipmentId, @Param("operatorId") Long operatorId,
        @Param("result") String result, @Param("startedAt") java.time.LocalDateTime startedAt,
        @Param("remarks") String remarks);

    @Update("UPDATE chip SET status = #{status}, current_step_id = #{stepId} WHERE id = #{id}")
    int updateProgress(@Param("id") Long id, @Param("status") String status, @Param("stepId") Long stepId);

    @Select("""
        SELECT r.id, r.report_code AS reportCode, t.task_code AS taskCode,
               s.step_name AS stepName, t.sequence_no AS sequenceNo,
               e.equipment_name AS equipmentName, u.real_name AS operatorName,
               r.input_qty AS inputQty, r.good_qty AS goodQty,
               r.defect_qty AS defectQty, r.reported_at AS reportedAt
        FROM production_report r
        JOIN operation_task t ON t.id = r.operation_task_id
        JOIN process_step s ON s.id = t.process_step_id
        LEFT JOIN equipment e ON e.id = r.equipment_id
        LEFT JOIN sys_user u ON u.id = r.operator_id
        WHERE t.lot_id = #{lotId}
        ORDER BY r.reported_at DESC, r.id DESC
        """)
    List<Map<String, Object>> findLotReports(@Param("lotId") Long lotId);

    @Select("""
        SELECT cp.id, cp.result, cp.processed_at AS processedAt,
               cp.started_at AS startedAt, cp.completed_at AS completedAt,
               cp.process_parameters AS processParameters, cp.remarks,
               s.step_name AS stepName, e.equipment_name AS equipmentName,
               u.real_name AS operatorName, r.report_code AS reportCode
        FROM chip_process cp
        JOIN process_step s ON s.id = cp.process_step_id
        LEFT JOIN equipment e ON e.id = cp.equipment_id
        LEFT JOIN sys_user u ON u.id = cp.operator_id
        LEFT JOIN production_report r ON r.id = cp.production_report_id
        WHERE cp.chip_id = #{chipId}
        ORDER BY cp.processed_at DESC, cp.id DESC
        """)
    List<Map<String, Object>> findChipProcesses(@Param("chipId") Long chipId);
}
