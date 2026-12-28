
package com.chipflow.chipflowserver.mapper;

import com.chipflow.chipflowserver.entity.ProductionLine;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ProductionLineMapper {

    @Select("""
        SELECT *
        FROM production_line
        WHERE status = 1
        ORDER BY id DESC
        """)
    List<ProductionLine> findAllActive();
}
