
package com.chipflow.chipflowserver.mapper;

import com.chipflow.chipflowserver.entity.ProductionLot;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProductionLotMapper {

    @Update("UPDATE production_lot SET input_qty = input_qty + #{qty} WHERE id = #{id} AND status = 'IN_PROGRESS'")
    int addInputQuantity(@Param("id") Long id, @Param("qty") int qty);

    /**
     * 统计工单下的生产批次数量
     */
    @Select("""
        SELECT COUNT(*)
        FROM production_lot
        WHERE work_order_id = #{workOrderId}
        """)
    int countByWorkOrderId(@Param("workOrderId") Long workOrderId);

    /**
     * 查询所有生产批次
     */
    @Select("""
        SELECT
            pl.*,
            wo.order_code AS work_order_code
        FROM production_lot pl
        LEFT JOIN work_order wo ON pl.work_order_id = wo.id
        ORDER BY pl.id DESC
        """)
    List<ProductionLot> findAll();

    /**
     * 根据工单ID查询批次
     */
    @Select("""
        SELECT
            pl.*,
            wo.order_code AS work_order_code
        FROM production_lot pl
        LEFT JOIN work_order wo ON pl.work_order_id = wo.id
        WHERE pl.work_order_id = #{workOrderId}
        ORDER BY pl.id DESC
        """)
    List<ProductionLot> findByWorkOrderId(
            @Param("workOrderId") Long workOrderId
    );

    /**
     * 根据批次ID查询
     */
    @Select("""
        SELECT
            pl.*,
            wo.order_code AS work_order_code
        FROM production_lot pl
        LEFT JOIN work_order wo ON pl.work_order_id = wo.id
        WHERE pl.id = #{id}
        """)
    ProductionLot findById(@Param("id") Long id);

    /**
     * 根据批次ID查询并锁定批次记录
     */
    @Select("""
        SELECT *
        FROM production_lot
        WHERE id = #{id}
        FOR UPDATE
        """)
    ProductionLot findByIdForUpdate(@Param("id") Long id);

    /**
     * 根据批次编号查询
     */
    @Select("""
        SELECT *
        FROM production_lot
        WHERE lot_code = #{lotCode}
        """)
    ProductionLot findByLotCode(
            @Param("lotCode") String lotCode
    );

    /**
     * 查询工单已分配的批次计划总数量
     */
    @Select("""
        SELECT COALESCE(SUM(planned_qty), 0)
        FROM production_lot
        WHERE work_order_id = #{workOrderId}
        """)
    Integer sumPlannedQtyByWorkOrderId(
            @Param("workOrderId") Long workOrderId
    );

    /**
     * 新增生产批次
     */
    @Insert("""
        INSERT INTO production_lot (
            lot_code,
            work_order_id,
            planned_qty,
            input_qty,
            completed_qty,
            good_qty,
            defect_qty,
            status
        ) VALUES (
            #{lotCode},
            #{workOrderId},
            #{plannedQty},
            0,
            0,
            0,
            0,
            'CREATED'
        )
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ProductionLot productionLot);

    /**
     * 修改待生产批次
     */
    @Update("""
        UPDATE production_lot
        SET planned_qty = #{plannedQty}
        WHERE id = #{id}
          AND status = 'CREATED'
        """)
    int update(ProductionLot productionLot);

    /**
     * 启动批次
     */
    @Update("""
        UPDATE production_lot
        SET status = 'IN_PROGRESS',
            started_at = NOW()
        WHERE id = #{id}
          AND status = 'CREATED'
        """)
    int startProduction(@Param("id") Long id);

    /**
     * 暂停批次
     */
    @Update("""
        UPDATE production_lot
        SET status = 'HOLD'
        WHERE id = #{id}
          AND status = 'IN_PROGRESS'
        """)
    int hold(@Param("id") Long id);

    /**
     * 恢复批次
     */
    @Update("""
        UPDATE production_lot
        SET status = 'IN_PROGRESS'
        WHERE id = #{id}
          AND status = 'HOLD'
        """)
    int resume(@Param("id") Long id);

    /**
     * 更新批次累计生产数量
     */
    @Update("""
        UPDATE production_lot
        SET input_qty = #{inputQty},
            completed_qty = #{completedQty},
            good_qty = #{goodQty},
            defect_qty = #{defectQty}
        WHERE id = #{id}
          AND status = 'IN_PROGRESS'
        """)
    int updateProductionQuantities(ProductionLot lot);

    /**
     * 将生产批次更新为已完成
     */
    @Update("""
        UPDATE production_lot
        SET status = 'COMPLETED',
            completed_at = NOW()
        WHERE id = #{id}
          AND status = 'IN_PROGRESS'
        """)
    int completeProduction(@Param("id") Long id);

    /**
     * 删除待生产批次
     * 只有 CREATED 状态允许删除
     */
    @Delete("""
        DELETE FROM production_lot
        WHERE id = #{id}
          AND status = 'CREATED'
        """)
    int delete(@Param("id") Long id);
}
