package com.chipflow.chipflowserver.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Product {

    private Long id;

    private String productCode;

    private String productName;

    private String productType;

    private String specification;

    private String unit;

    private Integer status;

    private String description;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}