package com.chipflow.chipflowserver.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ProcessRoute {

    private Long id;
    private String routeCode;
    private String routeName;
    private Long productId;

    // 查询时通过 JOIN product 表获取，不是 process_route 的数据库字段
    private String productName;

    private String description;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}