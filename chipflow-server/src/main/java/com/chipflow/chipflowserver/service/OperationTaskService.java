
package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.entity.OperationTask;

import java.util.List;

public interface OperationTaskService {

    /**
     * 根据生产批次查询全部工序任务
     */
    List<OperationTask> findByLotId(Long lotId);

    /**
     * 为没有工序任务的生产中批次补生成任务
     */
    void generateMissingTasks(Long lotId);

    /**
     * 为工序任务分配设备
     */
    void assignEquipment(Long taskId, Long equipmentId);
}
