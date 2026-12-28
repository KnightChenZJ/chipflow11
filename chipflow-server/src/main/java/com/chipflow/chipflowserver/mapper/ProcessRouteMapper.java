package com.chipflow.chipflowserver.mapper;

import com.chipflow.chipflowserver.entity.ProcessRoute;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProcessRouteMapper {

    // 查询全部工艺路线
    @Select("""
        SELECT
            r.*,
            p.product_name AS product_name
        FROM process_route r
        LEFT JOIN product p ON r.product_id = p.id
        ORDER BY r.id DESC
        """)
    List<ProcessRoute> findAll();

    // 根据ID查询
    @Select("""
        SELECT
            r.*,
            p.product_name AS product_name
        FROM process_route r
        LEFT JOIN product p ON r.product_id = p.id
        WHERE r.id = #{id}
        """)
    ProcessRoute findById(@Param("id") Long id);

    // 根据路线编号查询
    @Select("""
        SELECT *
        FROM process_route
        WHERE route_code = #{routeCode}
        """)
    ProcessRoute findByRouteCode(
            @Param("routeCode") String routeCode
    );

    // 新增工艺路线
    @Insert("""
        INSERT INTO process_route (
            route_code,
            route_name,
            product_id,
            description
        ) VALUES (
            #{routeCode},
            #{routeName},
            #{productId},
            #{description}
        )
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ProcessRoute processRoute);

    // 修改工艺路线
    @Update("""
        UPDATE process_route
        SET route_code = #{routeCode},
            route_name = #{routeName},
            product_id = #{productId},
            description = #{description},
            status = #{status}
        WHERE id = #{id}
        """)
    int update(ProcessRoute processRoute);

    // 停用工艺路线，不物理删除
    @Update("""
        UPDATE process_route
        SET status = 0
        WHERE id = #{id}
        """)
    int disableById(@Param("id") Long id);
}