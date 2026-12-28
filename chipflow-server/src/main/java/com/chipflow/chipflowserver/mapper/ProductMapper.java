package com.chipflow.chipflowserver.mapper;

import com.chipflow.chipflowserver.entity.Product;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProductMapper {

    /**
     * 查询全部产品
     */
    @Select("SELECT * FROM product ORDER BY id DESC")
    List<Product> findAll();

    /**
     * 根据 ID 查询
     */
    @Select("SELECT * FROM product WHERE id = #{id}")
    Product findById(@Param("id") Long id);

    /**
     * 根据产品编号查询
     */
    @Select("SELECT * FROM product WHERE product_code = #{productCode}")
    Product findByProductCode(
            @Param("productCode") String productCode
    );

    /**
     * 新增产品
     */
    @Insert("""
        INSERT INTO product (
            product_code,
            product_name,
            product_type,
            specification,
            unit,
            description
        ) VALUES (
            #{productCode},
            #{productName},
            #{productType},
            #{specification},
            #{unit},
            #{description}
        )
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Product product);

    /**
     * 修改产品
     */
    @Update("""
        UPDATE product
        SET
            product_code = #{productCode},
            product_name = #{productName},
            product_type = #{productType},
            specification = #{specification},
            unit = #{unit},
            status = #{status},
            description = #{description}
        WHERE id = #{id}
        """)
    int update(Product product);

    /**
     * 删除产品
     */
    @Delete("DELETE FROM product WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}