package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.dto.ProductCreateDTO;
import com.chipflow.chipflowserver.dto.ProductUpdateDTO;
import com.chipflow.chipflowserver.entity.Product;

import java.util.List;

public interface ProductService {

    List<Product> findAll();

    Product findById(Long id);

    Product findByProductCode(String productCode);

    Product createProduct(ProductCreateDTO dto);

    Product updateProduct(Long id, ProductUpdateDTO dto);

    void deleteProduct(Long id);
}