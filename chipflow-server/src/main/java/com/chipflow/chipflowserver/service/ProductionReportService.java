
package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.dto.ProductionReportRequest;
import com.chipflow.chipflowserver.entity.ProductionReport;

import java.util.List;

public interface ProductionReportService {

    /**
     * 开始执行工序任务
     */
    void startTask(Long taskId, Long operatorId);

    /**
     * 提交生产报工
     */
    void submitReport(
            ProductionReportRequest request,
            Long operatorId
    );

    /**
     * 确认工序完工
     */
    void completeTask(Long taskId, Long operatorId);

    /**
     * 查询全部生产报工记录
     */
    List<ProductionReport> findAll();

    /**
     * 根据工序任务查询报工记录
     */
    List<ProductionReport> findByTaskId(Long taskId);
}
