package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.dto.ProductCreateDTO;
import com.chipflow.chipflowserver.dto.ProductUpdateDTO;
import com.chipflow.chipflowserver.entity.Product;
import com.chipflow.chipflowserver.mapper.ProductMapper;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;

    public ProductServiceImpl(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    @Override
    public List<Product> findAll() {
        return productMapper.findAll();
    }

    @Override
    public Product findById(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("产品ID不合法");
        }

        Product product = productMapper.findById(id);

        if (product == null) {
            throw new IllegalArgumentException("产品不存在");
        }

        return product;
    }

    @Override
    public Product findByProductCode(String productCode) {

        if (productCode == null || productCode.trim().isEmpty()) {
            throw new IllegalArgumentException("产品编号不能为空");
        }

        Product product =
                productMapper.findByProductCode(productCode.trim());

        if (product == null) {
            throw new IllegalArgumentException("产品不存在");
        }

        return product;
    }

    @Override
    @Transactional
    public Product createProduct(ProductCreateDTO dto) {

        String productCode = dto.getProductCode().trim();

        // 检查产品编号是否重复
        Product existing =
                productMapper.findByProductCode(productCode);

        if (existing != null) {
            throw new IllegalArgumentException("产品编号已经存在");
        }

        Product product = new Product();

        product.setProductCode(productCode);
        product.setProductName(dto.getProductName().trim());
        product.setProductType(dto.getProductType());
        product.setSpecification(dto.getSpecification());

        product.setUnit(
                dto.getUnit() == null || dto.getUnit().trim().isEmpty()
                        ? "颗"
                        : dto.getUnit().trim()
        );

        product.setDescription(dto.getDescription());

        productMapper.insert(product);

        return product;
    }

    @Override
    @Transactional
    public Product updateProduct(Long id, ProductUpdateDTO dto) {

        Product product = findById(id);

        String productCode = dto.getProductCode().trim();

        // 检查编号是否被其他产品使用
        Product existing =
                productMapper.findByProductCode(productCode);

        if (existing != null && !existing.getId().equals(id)) {
            throw new IllegalArgumentException("产品编号已经被其他产品使用");
        }

        product.setProductCode(productCode);
        product.setProductName(dto.getProductName().trim());
        product.setProductType(dto.getProductType());
        product.setSpecification(dto.getSpecification());
        product.setUnit(dto.getUnit());
        product.setStatus(dto.getStatus());
        product.setDescription(dto.getDescription());

        productMapper.update(product);

        return productMapper.findById(id);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {

        // 确认产品存在
        findById(id);

        int rows = productMapper.deleteById(id);

        if (rows == 0) {
            throw new IllegalArgumentException("产品删除失败");
        }
    }
}