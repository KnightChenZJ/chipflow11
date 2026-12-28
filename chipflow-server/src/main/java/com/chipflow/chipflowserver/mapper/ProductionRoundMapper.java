
package com.chipflow.chipflowserver.mapper;

import com.chipflow.chipflowserver.entity.ProductionRound;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProductionRoundMapper {

    /**
     * 查询批次下的全部生产轮次
     */
    @Select("""
        SELECT *
        FROM production_round
        WHERE lot_id = #{lotId}
        ORDER BY round_no ASC
        """)
    List<ProductionRound> findByLotId(
            @Param("lotId") Long lotId
    );

    /**
     * 查询批次当前最大轮次编号
     */
    @Select("""
        SELECT COALESCE(MAX(round_no), 0)
        FROM production_round
        WHERE lot_id = #{lotId}
        """)
    int findMaxRoundNo(
            @Param("lotId") Long lotId
    );

    /**
     * 根据轮次ID查询轮次，不加锁
     */
    @Select("""
        SELECT *
        FROM production_round
        WHERE id = #{id}
        """)
    ProductionRound findById(
            @Param("id") Long id
    );

    /**
     * 根据轮次ID查询并锁定轮次
     */
    @Select("""
        SELECT *
        FROM production_round
        WHERE id = #{id}
        FOR UPDATE
        """)
    ProductionRound findByIdForUpdate(
            @Param("id") Long id
    );

    /**
     * 查询指定批次的指定轮次并锁定
     */
    @Select("""
        SELECT *
        FROM production_round
        WHERE lot_id = #{lotId}
          AND round_no = #{roundNo}
        FOR UPDATE
        """)
    ProductionRound findByLotIdAndRoundNoForUpdate(
            @Param("lotId") Long lotId,
            @Param("roundNo") Integer roundNo
    );

    /**
     * 创建生产轮次
     */
    @Insert("""
        INSERT INTO production_round (
            lot_id,
            round_no,
            status,
            planned_qty,
            input_qty,
            completed_qty,
            good_qty,
            defect_qty
        ) VALUES (
            #{lotId},
            #{roundNo},
            #{status},
            #{plannedQty},
            0,
            0,
            0,
            0
        )
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ProductionRound round);

    /**
     * 将轮次更新为执行中
     */
    @Update("""
        UPDATE production_round
        SET
            status = 'IN_PROGRESS',
            started_at = NOW()
        WHERE id = #{id}
          AND status = 'PENDING'
        """)
    int startRound(
            @Param("id") Long id
    );

    /**
     * 更新轮次生产数量
     */
    @Update("""
        UPDATE production_round
        SET
            input_qty = #{inputQty},
            completed_qty = #{completedQty},
            good_qty = #{goodQty},
            defect_qty = #{defectQty}
        WHERE id = #{id}
          AND status = 'IN_PROGRESS'
        """)
    int updateQuantities(ProductionRound round);

    /**
     * 将轮次更新为已完成
     */
    @Update("""
        UPDATE production_round
        SET
            status = 'COMPLETED',
            completed_at = NOW()
        WHERE id = #{id}
          AND status = 'IN_PROGRESS'
        """)
    int completeRound(
            @Param("id") Long id
    );
}
