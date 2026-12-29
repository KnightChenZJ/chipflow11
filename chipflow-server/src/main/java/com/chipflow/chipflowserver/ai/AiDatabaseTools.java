package com.chipflow.chipflowserver.ai;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 供 Spring AI 调用的只读、脱敏数据库查询工具。
 * 严格禁止查询 sys_user 等包含账号、密码、手机号、邮箱的隐私表。
 */
@Component
public class AiDatabaseTools {

    private final JdbcTemplate jdbcTemplate;

    public AiDatabaseTools(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Tool(description = "查询生产运营概览统计，包括工单总数、生产批次总数、设备总数、芯片良品与不良品总数")
    public Map<String, Object> getProductionSummary() {
        return jdbcTemplate.queryForMap("""
            SELECT
                (SELECT COUNT(*) FROM work_order) AS workOrderCount,
                (SELECT COUNT(*) FROM production_lot) AS lotCount,
                (SELECT COUNT(*) FROM equipment) AS equipmentCount,
                (SELECT COALESCE(SUM(good_qty), 0) FROM production_lot) AS totalGoodQty,
                (SELECT COALESCE(SUM(defect_qty), 0) FROM production_lot) AS totalDefectQty
            """);
    }

    @Tool(description = "查询生产工单列表，可按状态筛选（如 CREATED, IN_PROGRESS, COMPLETED, CANCELLED），不传则返回最近10条")
    public List<Map<String, Object>> queryWorkOrders(
            @ToolParam(description = "工单状态，可选值：CREATED, IN_PROGRESS, COMPLETED, CANCELLED，可为空", required = false)
            String status
    ) {
        if (status != null && !status.isBlank()) {
            return jdbcTemplate.queryForList("""
                SELECT w.order_code, p.product_name, w.planned_qty, w.input_qty, w.good_qty, w.defect_qty, w.status
                FROM work_order w
                LEFT JOIN product p ON w.product_id = p.id
                WHERE w.status = ?
                ORDER BY w.id DESC
                LIMIT 10
                """, status.trim());
        }
        return jdbcTemplate.queryForList("""
            SELECT w.order_code, p.product_name, w.planned_qty, w.input_qty, w.good_qty, w.defect_qty, w.status
            FROM work_order w
            LEFT JOIN product p ON w.product_id = p.id
            ORDER BY w.id DESC
            LIMIT 10
            """);
    }

    @Tool(description = "查询生产批次列表，可按状态筛选（如 CREATED, IN_PROGRESS, COMPLETED），不传则返回最近10条")
    public List<Map<String, Object>> queryProductionLots(
            @ToolParam(description = "批次状态，可选值：CREATED, IN_PROGRESS, COMPLETED，可为空", required = false)
            String status
    ) {
        if (status != null && !status.isBlank()) {
            return jdbcTemplate.queryForList("""
                SELECT lot.lot_code, w.order_code, p.product_name, lot.planned_qty, lot.input_qty, lot.good_qty, lot.defect_qty, lot.status
                FROM production_lot lot
                LEFT JOIN work_order w ON lot.work_order_id = w.id
                LEFT JOIN product p ON w.product_id = p.id
                WHERE lot.status = ?
                ORDER BY lot.id DESC
                LIMIT 10
                """, status.trim());
        }
        return jdbcTemplate.queryForList("""
            SELECT lot.lot_code, w.order_code, p.product_name, lot.planned_qty, lot.input_qty, lot.good_qty, lot.defect_qty, lot.status
            FROM production_lot lot
            LEFT JOIN work_order w ON lot.work_order_id = w.id
            LEFT JOIN product p ON w.product_id = p.id
            ORDER BY lot.id DESC
            LIMIT 10
            """);
    }

    @Tool(description = "查询设备台账与运行状态，可按状态筛选（如 IDLE, RUNNING, MAINTENANCE, FAULT），不传则返回最近15台设备")
    public List<Map<String, Object>> queryEquipments(
            @ToolParam(description = "设备状态，可选值：IDLE, RUNNING, MAINTENANCE, FAULT，可为空", required = false)
            String status
    ) {
        if (status != null && !status.isBlank()) {
            return jdbcTemplate.queryForList("""
                SELECT e.equipment_code, e.equipment_name, pl.line_name, e.status
                FROM equipment e
                LEFT JOIN production_line pl ON e.production_line_id = pl.id
                WHERE e.status = ?
                ORDER BY e.id DESC
                LIMIT 15
                """, status.trim());
        }
        return jdbcTemplate.queryForList("""
            SELECT e.equipment_code, e.equipment_name, pl.line_name, e.status
            FROM equipment e
            LEFT JOIN production_line pl ON e.production_line_id = pl.id
            ORDER BY e.id DESC
            LIMIT 15
            """);
    }

    @Tool(description = "根据芯片编码查询芯片的加工记录和不良工序情况")
    public List<Map<String, Object>> queryChipTrace(
            @ToolParam(description = "芯片编码，例如 CHIP-xxx")
            String chipCode
    ) {
        if (chipCode == null || chipCode.isBlank()) {
            return List.of();
        }
        return jdbcTemplate.queryForList("""
            SELECT c.chip_code, c.status AS chip_status, r.step_name, r.result, r.processed_at
            FROM chip_unit c
            LEFT JOIN chip_process_record r ON c.id = r.chip_id
            WHERE c.chip_code = ?
            ORDER BY r.id ASC
            """, chipCode.trim());
    }
}
