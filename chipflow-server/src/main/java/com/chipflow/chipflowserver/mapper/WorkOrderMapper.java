
package com.chipflow.chipflowserver.mapper;

import com.chipflow.chipflowserver.entity.WorkOrder;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface WorkOrderMapper {

    /**
     * 查询工单列表
     */
    @Select("""
        SELECT
            w.*,
            p.product_name AS product_name,
            rv.route_id AS route_id,
            r.route_name AS route_name,
            rv.version_no AS version_no,
            pl.line_name AS production_line_name,
            COALESCE((
                SELECT SUM(GREATEST(0, lot.good_qty - lot.planned_qty))
                FROM production_lot lot
                WHERE lot.work_order_id = w.id
            ), 0) AS overproduction_qty
        FROM work_order w
        LEFT JOIN product p ON w.product_id = p.id
        LEFT JOIN process_route_version rv ON w.route_version_id = rv.id
        LEFT JOIN process_route r ON rv.route_id = r.id
        LEFT JOIN production_line pl ON w.production_line_id = pl.id
        ORDER BY w.id DESC
        """)
    List<WorkOrder> findAll();

    /**
     * 根据ID查询工单
     */
    @Select("""
        SELECT
            w.*,
            p.product_name AS product_name,
            rv.route_id AS route_id,
            r.route_name AS route_name,
            rv.version_no AS version_no,
            pl.line_name AS production_line_name,
            COALESCE((
                SELECT SUM(GREATEST(0, lot.good_qty - lot.planned_qty))
                FROM production_lot lot
                WHERE lot.work_order_id = w.id
            ), 0) AS overproduction_qty
        FROM work_order w
        LEFT JOIN product p ON w.product_id = p.id
        LEFT JOIN process_route_version rv ON w.route_version_id = rv.id
        LEFT JOIN process_route r ON rv.route_id = r.id
        LEFT JOIN production_line pl ON w.production_line_id = pl.id
        WHERE w.id = #{id}
        """)
    WorkOrder findById(@Param("id") Long id);

    /**
     * 查询工单编号是否存在
     */
    @Select("""
        SELECT * FROM work_order
        WHERE order_code = #{orderCode}
        """)
    WorkOrder findByOrderCode(
            @Param("orderCode") String orderCode
    );

    /**
     * 检查生产线是否存在
     */
    @Select("""
        SELECT COUNT(*)
        FROM production_line
        WHERE id = #{id}
          AND status = 1
        """)
    int countActiveProductionLineById(@Param("id") Long id);

    /**
     * 创建工单
     */
    @Insert("""
        INSERT INTO work_order (
            order_code,
            product_id,
            route_id,
            route_version_id,
            production_line_id,
            planned_qty,
            planned_start_at,
            planned_end_at,
            description
        ) VALUES (
            #{orderCode},
            #{productId},
            #{routeId},
            #{routeVersionId},
            #{productionLineId},
            #{plannedQty},
            #{plannedStartAt},
            #{plannedEndAt},
            #{description}
        )
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(WorkOrder workOrder);

    /**
     * 修改待生产工单
     */
    @Update("""
        UPDATE work_order
        SET
            product_id = #{productId},
            route_id = #{routeId},
            route_version_id = #{routeVersionId},
            production_line_id = #{productionLineId},
            planned_qty = #{plannedQty},
            planned_start_at = #{plannedStartAt},
            planned_end_at = #{plannedEndAt},
            description = #{description}
        WHERE id = #{id}
          AND status = 'CREATED'
        """)
    int update(WorkOrder workOrder);

    /**
     * 开始生产
     */
    @Update("""
        UPDATE work_order
        SET
            status = 'IN_PROGRESS',
            actual_start_at = NOW()
        WHERE id = #{id}
          AND status = 'CREATED'
        """)
    int startProduction(@Param("id") Long id);

    /**
     * 取消工单
     */
    @Update("""
        UPDATE work_order
        SET status = 'CANCELLED'
        WHERE id = #{id}
          AND status = 'CREATED'
        """)
    int cancel(@Param("id") Long id);

    /**
     * 查询并锁定工单，防止并发创建批次时超额分配
     */
    @Select("""
        SELECT *
        FROM work_order
        WHERE id = #{id}
        FOR UPDATE
        """)
    WorkOrder findByIdForUpdate(@Param("id") Long id);

    /**
     * 根据所属批次重新汇总工单生产数量
     *
     * 工单只有在计划数量全部分配，
     * 并且所有批次均已完成时，才自动完工。
     */
    @Update("""
        UPDATE work_order
        SET
            input_qty = (
                SELECT COALESCE(SUM(lot.input_qty), 0)
                FROM production_lot lot
                WHERE lot.work_order_id = #{workOrderId}
            ),
            completed_qty = (
                SELECT COALESCE(SUM(lot.completed_qty), 0)
                FROM production_lot lot
                WHERE lot.work_order_id = #{workOrderId}
            ),
            good_qty = (
                SELECT COALESCE(SUM(lot.good_qty), 0)
                FROM production_lot lot
                WHERE lot.work_order_id = #{workOrderId}
            ),
            defect_qty = (
                SELECT COALESCE(SUM(lot.defect_qty), 0)
                FROM production_lot lot
                WHERE lot.work_order_id = #{workOrderId}
            ),
            status = CASE
                WHEN status <> 'CANCELLED'
                 AND (
                    SELECT COALESCE(SUM(lot.planned_qty), 0)
                    FROM production_lot lot
                    WHERE lot.work_order_id = #{workOrderId}
                 ) >= planned_qty
                 AND NOT EXISTS (
                    SELECT 1
                    FROM production_lot lot
                    WHERE lot.work_order_id = #{workOrderId}
                      AND lot.status <> 'COMPLETED'
                 )
                THEN 'COMPLETED'
                ELSE status
            END,
            actual_end_at = CASE
                WHEN status <> 'CANCELLED'
                 AND (
                    SELECT COALESCE(SUM(lot.planned_qty), 0)
                    FROM production_lot lot
                    WHERE lot.work_order_id = #{workOrderId}
                 ) >= planned_qty
                 AND NOT EXISTS (
                    SELECT 1
                    FROM production_lot lot
                    WHERE lot.work_order_id = #{workOrderId}
                      AND lot.status <> 'COMPLETED'
                 )
                THEN COALESCE(actual_end_at, NOW())
                ELSE actual_end_at
            END
        WHERE id = #{workOrderId}
        """)
    int syncProductionSummary(
            @Param("workOrderId") Long workOrderId
    );
}
