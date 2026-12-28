package com.chipflow.chipflowserver.controller;

import com.chipflow.chipflowserver.common.ApiResponse;
import com.chipflow.chipflowserver.dto.ProductCreateDTO;
import com.chipflow.chipflowserver.dto.ProductUpdateDTO;
import com.chipflow.chipflowserver.entity.Product;
import com.chipflow.chipflowserver.service.ProductService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * 查询全部产品
     */
    @GetMapping
    public ApiResponse<List<Product>> findAll() {
        return ApiResponse.success(productService.findAll());
    }

    /**
     * 根据 ID 查询产品
     */
    @GetMapping("/{id}")
    public ApiResponse<Product> findById(
            @PathVariable Long id) {

        return ApiResponse.success(
                productService.findById(id)
        );
    }

    /**
     * 根据产品编号查询
     */
    @GetMapping("/code/{productCode}")
    public ApiResponse<Product> findByProductCode(
            @PathVariable String productCode) {

        return ApiResponse.success(
                productService.findByProductCode(productCode)
        );
    }

    /**
     * 新增产品
     */
    @PostMapping
    public ApiResponse<Product> createProduct(
            @Valid @RequestBody ProductCreateDTO dto) {

        Product product = productService.createProduct(dto);

        return ApiResponse.success("产品新增成功", product);
    }

    /**
     * 修改产品
     */
    @PutMapping("/{id}")
    public ApiResponse<Product> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductUpdateDTO dto) {

        Product product =
                productService.updateProduct(id, dto);

        return ApiResponse.success("产品修改成功", product);
    }

    /**
     * 删除产品
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteProduct(
            @PathVariable Long id) {

        productService.deleteProduct(id);

        return ApiResponse.success("产品删除成功", null);
    }
}