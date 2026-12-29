package com.chipflow.chipflowserver.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

@Mapper
public interface DashboardMapper {
    @Select("""
        SELECT
          (SELECT COUNT(*) FROM product) AS productCount,
          (SELECT COUNT(*) FROM work_order) AS orderCount,
          (SELECT COUNT(*) FROM production_lot) AS lotCount,
          (SELECT COUNT(*) FROM production_lot WHERE status = 'IN_PROGRESS') AS activeLotCount,
          (SELECT COUNT(*) FROM chip) AS chipCount,
          (SELECT COUNT(*) FROM chip WHERE status = 'COMPLETED') AS passedCount,
          (SELECT COUNT(*) FROM chip WHERE status = 'FAILED') AS failedCount,
          (SELECT COUNT(*) FROM equipment) AS equipmentCount
        """)
    Map<String, Object> summary();

    @Select("""
        SELECT status, COUNT(*) AS totalCount FROM production_lot GROUP BY status
        """)
    List<Map<String, Object>> lotStatuses();

    @Select("""
        SELECT status, COUNT(*) AS totalCount FROM equipment GROUP BY status
        """)
    List<Map<String, Object>> equipmentStatuses();

    @Select("""
        SELECT l.id, l.lot_code AS lotCode, w.order_code AS orderCode,
               p.product_name AS productName, l.planned_qty AS plannedQty,
               l.input_qty AS inputQty, l.good_qty AS goodQty,
               l.defect_qty AS defectQty, l.status
        FROM production_lot l
        JOIN work_order w ON w.id = l.work_order_id
        JOIN product p ON p.id = w.product_id
        ORDER BY l.id DESC LIMIT 8
        """)
    List<Map<String, Object>> recentLots();

    @Select("""
        SELECT w.order_code AS orderCode, p.product_name AS productName,
               w.planned_qty AS plannedQty, w.input_qty AS inputQty,
               w.good_qty AS goodQty, w.status
        FROM work_order w JOIN product p ON p.id = w.product_id
        ORDER BY w.id DESC LIMIT 8
        """)
    List<Map<String, Object>> recentOrders();

    @Select("""
        SELECT e.equipment_code AS equipmentCode, e.equipment_name AS equipmentName,
               e.equipment_type AS equipmentType, l.line_name AS lineName, e.status
        FROM equipment e LEFT JOIN production_line l ON l.id = e.production_line_id
        ORDER BY CASE WHEN e.status IN ('FAULT', 'MAINTENANCE', 'RUNNING') THEN 0 ELSE 1 END, e.id DESC
        LIMIT 8
        """)
    List<Map<String, Object>> equipmentList();

    @Select("""
        SELECT c.chip_code AS chipCode, l.lot_code AS lotCode,
               s.step_name AS stepName, cp.processed_at AS processedAt
        FROM chip_process cp JOIN chip c ON c.id = cp.chip_id
        JOIN production_lot l ON l.id = c.lot_id
        JOIN process_step s ON s.id = cp.process_step_id
        WHERE cp.result = 'FAIL'
        ORDER BY cp.processed_at DESC, cp.id DESC LIMIT 8
        """)
    List<Map<String, Object>> recentFailures();

    @Select("""
        SELECT r.report_code AS reportCode, l.lot_code AS lotCode,
               s.step_name AS stepName, r.good_qty AS goodQty,
               r.defect_qty AS defectQty, r.reported_at AS reportedAt
        FROM production_report r
        JOIN operation_task t ON t.id = r.operation_task_id
        JOIN production_lot l ON l.id = t.lot_id
        JOIN process_step s ON s.id = t.process_step_id
        ORDER BY r.reported_at DESC, r.id DESC LIMIT 8
        """)
    List<Map<String, Object>> recentReports();

    @Select("""
        SELECT s.id AS stepId, s.step_name AS stepName, COUNT(DISTINCT cp.chip_id) AS failedCount
        FROM chip_process cp JOIN process_step s ON s.id = cp.process_step_id
        WHERE cp.result = 'FAIL'
        GROUP BY s.id, s.step_name
        ORDER BY failedCount DESC, s.id DESC LIMIT 6
        """)
    List<Map<String, Object>> failureSteps();

    @Select("""
        WITH RECURSIVE days AS (
          SELECT CURDATE() - INTERVAL 6 DAY AS reportDay
          UNION ALL
          SELECT reportDay + INTERVAL 1 DAY FROM days WHERE reportDay < CURDATE()
        )
        SELECT DATE_FORMAT(d.reportDay, '%Y-%m-%d') AS day,
               COALESCE(SUM(r.good_qty), 0) AS goodQty,
               COALESCE(SUM(r.defect_qty), 0) AS defectQty
        FROM days d LEFT JOIN production_report r
          ON r.reported_at >= d.reportDay AND r.reported_at < d.reportDay + INTERVAL 1 DAY
        GROUP BY d.reportDay ORDER BY d.reportDay
        """)
    List<Map<String, Object>> dailyReports();
}
