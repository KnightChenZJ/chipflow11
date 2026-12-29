
package com.chipflow.chipflowserver.mapper;

import com.chipflow.chipflowserver.entity.OperationTask;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface OperationTaskMapper {

    /**
     * 查询批次下的全部工序任务，同时查询工序名称
     */
    @Select("""
        SELECT
            ot.*,
            ps.step_name AS step_name
        FROM operation_task ot
        LEFT JOIN process_step ps
            ON ot.process_step_id = ps.id
        WHERE ot.lot_id = #{lotId}
        ORDER BY ot.round_id ASC, ot.sequence_no ASC, ot.id ASC
        """)
    List<OperationTask> findByLotId(
            @Param("lotId") Long lotId
    );


    /**
     * 查询指定轮次下的全部工序任务
     */
    @Select("""
        SELECT
            ot.*,
            ps.step_name AS step_name
        FROM operation_task ot
        LEFT JOIN process_step ps
            ON ot.process_step_id = ps.id
        WHERE ot.lot_id = #{lotId}
          AND ot.round_id = #{roundId}
        ORDER BY ot.sequence_no ASC, ot.id ASC
        """)
    List<OperationTask> findByLotIdAndRoundId(
            @Param("lotId") Long lotId,
            @Param("roundId") Long roundId
    );


    /**
     * 查询批次下的工序任务总数（所有轮次）
     */
    @Select("""
        SELECT COUNT(*)
        FROM operation_task
        WHERE lot_id = #{lotId}
        """)
    int countByLotId(
            @Param("lotId") Long lotId
    );


    /**
     * 查询指定轮次下的工序任务数量
     */
    @Select("""
        SELECT COUNT(*)
        FROM operation_task
        WHERE lot_id = #{lotId}
          AND round_id = #{roundId}
        """)
    int countByLotIdAndRoundId(
            @Param("lotId") Long lotId,
            @Param("roundId") Long roundId
    );


    /**
     * 查询指定轮次尚未完成的任务数量
     */
    @Select("""
        SELECT COUNT(*)
        FROM operation_task
        WHERE lot_id = #{lotId}
          AND round_id = #{roundId}
          AND status NOT IN ('COMPLETED', 'SKIPPED')
        """)
    int countUncompletedByLotIdAndRoundId(
            @Param("lotId") Long lotId,
            @Param("roundId") Long roundId
    );

    @Update("""
        UPDATE operation_task SET status = 'SKIPPED', planned_qty = 0, actual_end_at = NOW()
        WHERE lot_id = #{lotId} AND round_id = #{roundId}
          AND sequence_no > #{sequenceNo} AND status = 'PENDING'
        """)
    int skipRemaining(@Param("lotId") Long lotId, @Param("roundId") Long roundId,
                      @Param("sequenceNo") Integer sequenceNo);


    /**
     * 根据任务ID查询工序任务，不加锁
     */
    @Select("""
        SELECT *
        FROM operation_task
        WHERE id = #{id}
        """)
    OperationTask findById(
            @Param("id") Long id
    );


    /**
     * 根据任务ID查询并锁定工序任务
     */
    @Select("""
        SELECT *
        FROM operation_task
        WHERE id = #{id}
        FOR UPDATE
        """)
    OperationTask findByIdForUpdate(
            @Param("id") Long id
    );


    /**
     * 检查设备是否已被其他正在执行的任务使用
     */
    @Select("""
        SELECT COUNT(*)
        FROM operation_task
        WHERE equipment_id = #{equipmentId}
          AND status = 'IN_PROGRESS'
          AND id != #{taskId}
        """)
    int countInProgressByEquipmentId(
            @Param("equipmentId") Long equipmentId,
            @Param("taskId") Long taskId
    );


    /**
     * 更新工序任务分配的设备
     */
    @Update("""
        UPDATE operation_task
        SET equipment_id = #{equipmentId}
        WHERE id = #{taskId}
        """)
    int updateEquipment(
            @Param("taskId") Long taskId,
            @Param("equipmentId") Long equipmentId
    );


    /**
     * 将已就绪的工序任务更新为执行中
     */
    @Update("""
        UPDATE operation_task
        SET
            status = 'IN_PROGRESS',
            actual_start_at = NOW()
        WHERE id = #{taskId}
          AND status = 'READY'
          AND equipment_id IS NOT NULL
        """)
    int startTask(
            @Param("taskId") Long taskId
    );


    /**
     * 累计工序任务的生产数量
     */
    @Update("""
        UPDATE operation_task
        SET
            input_qty = input_qty + #{inputQty},
            completed_qty = completed_qty + #{completedQty},
            good_qty = good_qty + #{goodQty},
            defect_qty = defect_qty + #{defectQty}
        WHERE id = #{taskId}
          AND status = 'IN_PROGRESS'
        """)
    int addReportQuantities(
            @Param("taskId") Long taskId,
            @Param("inputQty") Integer inputQty,
            @Param("completedQty") Integer completedQty,
            @Param("goodQty") Integer goodQty,
            @Param("defectQty") Integer defectQty
    );


    /**
     * 将正在执行的工序任务更新为已完成
     */
    @Update("""
        UPDATE operation_task
        SET
            status = 'COMPLETED',
            actual_end_at = NOW()
        WHERE id = #{taskId}
          AND status = 'IN_PROGRESS'
        """)
    int completeTask(
            @Param("taskId") Long taskId
    );


    /**
     * 查询当前轮次中，当前工序之后的下一道待处理工序
     * 不能跨轮次查询
     */
    @Select("""
        SELECT *
        FROM operation_task
        WHERE lot_id = #{lotId}
          AND round_id = #{roundId}
          AND sequence_no > #{sequenceNo}
          AND status = 'PENDING'
        ORDER BY sequence_no ASC, id ASC
        LIMIT 1
        FOR UPDATE
        """)
    OperationTask findNextPendingTaskForUpdate(
            @Param("lotId") Long lotId,
            @Param("roundId") Long roundId,
            @Param("sequenceNo") Integer sequenceNo
    );


    /**
     * 查询当前轮次中，当前工序之前最近的一道工序
     */
    @Select("""
        SELECT *
        FROM operation_task
        WHERE lot_id = #{lotId}
          AND round_id = #{roundId}
          AND sequence_no < #{sequenceNo}
        ORDER BY sequence_no DESC, id DESC
        LIMIT 1
        """)
    OperationTask findPreviousTask(
            @Param("lotId") Long lotId,
            @Param("roundId") Long roundId,
            @Param("sequenceNo") Integer sequenceNo
    );


    /**
     * 将下一道工序的计划数量更新为上一道工序的合格产出，
     * 同时将任务状态从 PENDING 更新为 READY
     */
    @Update("""
        UPDATE operation_task
        SET
            planned_qty = #{plannedQty},
            status = 'READY'
        WHERE id = #{taskId}
          AND status = 'PENDING'
        """)
    int updatePlannedQtyAndReady(
            @Param("taskId") Long taskId,
            @Param("plannedQty") Integer plannedQty
    );


    /**
     * 将下一道工序更新为已就绪
     */
    @Update("""
        UPDATE operation_task
        SET status = 'READY'
        WHERE id = #{taskId}
          AND status = 'PENDING'
        """)
    int readyNextTask(
            @Param("taskId") Long taskId
    );


    /**
     * 创建工序任务
     */
    @Insert("""
        INSERT INTO operation_task (
            task_code,
            lot_id,
            round_id,
            process_step_id,
            sequence_no,
            planned_qty,
            input_qty,
            completed_qty,
            good_qty,
            defect_qty,
            status
        ) VALUES (
            #{taskCode},
            #{lotId},
            #{roundId},
            #{processStepId},
            #{sequenceNo},
            #{plannedQty},
            0,
            0,
            0,
            0,
            #{status}
        )
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OperationTask task);

    /**
     * 暂停批次下处于就绪或执行中的工序任务
     */
    @Update("""
        UPDATE operation_task
        SET status = 'HOLD'
        WHERE lot_id = #{lotId}
          AND status IN ('READY', 'IN_PROGRESS')
        """)
    int holdActiveTasksByLotId(@Param("lotId") Long lotId);

    /**
     * 恢复批次下已暂停的工序任务
     */
    @Update("""
        UPDATE operation_task
        SET status = CASE WHEN input_qty > 0 THEN 'IN_PROGRESS' ELSE 'READY' END
        WHERE lot_id = #{lotId}
          AND status = 'HOLD'
        """)
    int resumeHeldTasksByLotId(@Param("lotId") Long lotId);
}
