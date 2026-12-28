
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
}
