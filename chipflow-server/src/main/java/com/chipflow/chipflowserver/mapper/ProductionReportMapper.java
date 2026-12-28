
package com.chipflow.chipflowserver.mapper;

import com.chipflow.chipflowserver.entity.ProductionReport;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProductionReportMapper {

    /**
     * 查询全部生产报工记录
     */
    @Select("""
        SELECT *
        FROM production_report
        ORDER BY reported_at DESC, id DESC
        """)
    List<ProductionReport> findAll();

    /**
     * 根据工序任务查询报工记录
     */
    @Select("""
        SELECT *
        FROM production_report
        WHERE operation_task_id = #{taskId}
        ORDER BY reported_at DESC, id DESC
        """)
    List<ProductionReport> findByTaskId(
            @Param("taskId") Long taskId
    );

    /**
     * 根据报工ID查询记录
     */
    @Select("""
        SELECT *
        FROM production_report
        WHERE id = #{id}
        """)
    ProductionReport findById(@Param("id") Long id);

    /**
     * 新增生产报工记录
     */
    @Insert("""
        INSERT INTO production_report (
            report_code,
            operation_task_id,
            operator_id,
            equipment_id,
            input_qty,
            completed_qty,
            good_qty,
            defect_qty,
            shift_code,
            started_at,
            ended_at,
            remarks
        ) VALUES (
            #{reportCode},
            #{operationTaskId},
            #{operatorId},
            #{equipmentId},
            #{inputQty},
            #{completedQty},
            #{goodQty},
            #{defectQty},
            #{shiftCode},
            #{startedAt},
            #{endedAt},
            #{remarks}
        )
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ProductionReport report);
}
