
package com.chipflow.chipflowserver.mapper;

import com.chipflow.chipflowserver.entity.OperationTask;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface OperationTaskMapper {

    /**
     * 查询批次下的全部工序任务
     */
    @Select("""
        SELECT *
        FROM operation_task
        WHERE lot_id = #{lotId}
        ORDER BY sequence_no ASC, id ASC
        """)
    List<OperationTask> findByLotId(
            @Param("lotId") Long lotId
    );

    /**
     * 查询批次下的工序任务数量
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
     * 创建工序任务
     */
    @Insert("""
        INSERT INTO operation_task (
            task_code,
            lot_id,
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
