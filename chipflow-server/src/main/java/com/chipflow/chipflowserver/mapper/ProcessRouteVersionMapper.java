
package com.chipflow.chipflowserver.mapper;

import com.chipflow.chipflowserver.entity.ProcessRouteVersion;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;
@Mapper
public interface ProcessRouteVersionMapper {

    @Select("""
        SELECT *
        FROM process_route_version
        WHERE route_id = #{routeId}
        ORDER BY created_at DESC, id DESC
        """)
    List<ProcessRouteVersion> findByRouteId(
            @Param("routeId") Long routeId);

    @Select("""
        SELECT *
        FROM process_route_version
        WHERE id = #{id}
        """)
    ProcessRouteVersion findById(@Param("id") Long id);

    @Select("""
        SELECT *
        FROM process_route_version
        WHERE route_id = #{routeId}
          AND version_no = #{versionNo}
        """)
    ProcessRouteVersion findByRouteIdAndVersionNo(
            @Param("routeId") Long routeId,
            @Param("versionNo") String versionNo);

    @Insert("""
        INSERT INTO process_route_version (
            route_id,
            version_no,
            status,
            effective_from,
            effective_to,
            description
        ) VALUES (
            #{routeId},
            #{versionNo},
            'DRAFT',
            #{effectiveFrom},
            #{effectiveTo},
            #{description}
        )
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ProcessRouteVersion version);

    @Update("""
        UPDATE process_route_version
        SET version_no = #{versionNo},
            effective_from = #{effectiveFrom},
            effective_to = #{effectiveTo},
            description = #{description}
        WHERE id = #{id}
          AND status = 'DRAFT'
        """)
    int updateDraft(ProcessRouteVersion version);

    @Update("""
    UPDATE process_route_version
    SET
        status = 'RELEASED',
        released_at = NOW(),
        effective_from = COALESCE(effective_from, #{effectiveFrom})
    WHERE id = #{id}
      AND status = 'DRAFT'
    """)
    int release(
            @Param("id") Long id,
            @Param("effectiveFrom") LocalDateTime effectiveFrom
    );

    @Update("""
    UPDATE process_route_version
    SET
        status = 'OBSOLETE',
        effective_to = COALESCE(effective_to, NOW())
    WHERE id = #{id}
      AND status = 'RELEASED'
    """)
    int obsolete(@Param("id") Long id);



    /**
     * 锁定工艺路线，避免同一条路线并发发布版本
     */
    @Select("""
    SELECT id
    FROM process_route
    WHERE id = #{routeId}
    FOR UPDATE
    """)
    Long lockRouteForUpdate(@Param("routeId") Long routeId);


    /**
     * 检查已发布版本的生效时间是否重叠
     *
     * 时间区间采用左闭右开：[effectiveFrom, effectiveTo)
     */
    @Select("""
    SELECT COUNT(*)
    FROM process_route_version
    WHERE route_id = #{routeId}
      AND status = 'RELEASED'
      AND (#{effectiveTo} IS NULL OR effective_from < #{effectiveTo})
      AND (effective_to IS NULL OR effective_to > #{effectiveFrom})
      AND id != #{excludeId}
    """)
    int countOverlappingReleasedVersions(
            @Param("routeId") Long routeId,
            @Param("effectiveFrom") LocalDateTime effectiveFrom,
            @Param("effectiveTo") LocalDateTime effectiveTo,
            @Param("excludeId") Long excludeId
    );
    /**
     * 查询并锁定版本记录
     */
    @Select("""
    SELECT *
    FROM process_route_version
    WHERE id = #{id}
    FOR UPDATE
    """)
    ProcessRouteVersion findByIdForUpdate(@Param("id") Long id);
}




