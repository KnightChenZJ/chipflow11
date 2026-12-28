
package com.chipflow.chipflowserver.mapper;

import com.chipflow.chipflowserver.entity.ProcessStep;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProcessStepMapper {

    @Select("""
        SELECT *
        FROM process_step
        WHERE route_version_id = #{routeVersionId}
        ORDER BY sequence_no ASC, id ASC
        """)
    List<ProcessStep> findByRouteVersionId(
            @Param("routeVersionId") Long routeVersionId);

    @Select("""
        SELECT *
        FROM process_step
        WHERE id = #{id}
        """)
    ProcessStep findById(@Param("id") Long id);

    @Select("""
        SELECT COUNT(*)
        FROM process_step
        WHERE route_version_id = #{routeVersionId}
        """)
    int countByRouteVersionId(
            @Param("routeVersionId") Long routeVersionId);

    @Select("""
        SELECT *
        FROM process_step
        WHERE route_version_id = #{routeVersionId}
          AND step_code = #{stepCode}
        """)
    ProcessStep findByVersionIdAndStepCode(
            @Param("routeVersionId") Long routeVersionId,
            @Param("stepCode") String stepCode);

    @Select("""
        SELECT *
        FROM process_step
        WHERE route_version_id = #{routeVersionId}
          AND sequence_no = #{sequenceNo}
        """)
    ProcessStep findByVersionIdAndSequenceNo(
            @Param("routeVersionId") Long routeVersionId,
            @Param("sequenceNo") Integer sequenceNo);

    @Insert("""
        INSERT INTO process_step (
            route_version_id,
            step_code,
            step_name,
            sequence_no,
            description,
            standard_duration_minutes,
            required_equipment_type,
            is_quality_checkpoint
        ) VALUES (
            #{routeVersionId},
            #{stepCode},
            #{stepName},
            #{sequenceNo},
            #{description},
            #{standardDurationMinutes},
            #{requiredEquipmentType},
            #{isQualityCheckpoint}
        )
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ProcessStep step);

    @Update("""
        UPDATE process_step
        SET step_code = #{stepCode},
            step_name = #{stepName},
            sequence_no = #{sequenceNo},
            description = #{description},
            standard_duration_minutes = #{standardDurationMinutes},
            required_equipment_type = #{requiredEquipmentType},
            is_quality_checkpoint = #{isQualityCheckpoint}
        WHERE id = #{id}
        """)
    int update(ProcessStep step);

    @Delete("""
        DELETE FROM process_step
        WHERE id = #{id}
        """)
    int deleteById(@Param("id") Long id);
}
