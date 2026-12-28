package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.entity.OperationTask;

import java.util.List;

public interface OperationTaskService {

    /**
     * 根据生产批次查询全部工序任务
     */
    List<OperationTask> findByLotId(Long lotId);
}