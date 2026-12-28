
package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.entity.Equipment;
import com.chipflow.chipflowserver.entity.OperationTask;
import com.chipflow.chipflowserver.entity.ProcessStep;
import com.chipflow.chipflowserver.entity.ProductionLot;
import com.chipflow.chipflowserver.entity.ProductionRound;
import com.chipflow.chipflowserver.entity.WorkOrder;
import com.chipflow.chipflowserver.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OperationTaskServiceImpl implements OperationTaskService {

    private final OperationTaskMapper operationTaskMapper;
    private final ProductionLotMapper productionLotMapper;
    private final ProductionRoundMapper productionRoundMapper;
    private final WorkOrderMapper workOrderMapper;
    private final EquipmentMapper equipmentMapper;
    private final ProcessStepMapper processStepMapper;

    /**
     * 根据生产批次查询工序任务
     */
    @Override
    public List<OperationTask> findByLotId(Long lotId) {
        return operationTaskMapper.findByLotId(lotId);
    }

    /**
     * 旧的任务补生成入口已停用。
     * 工序任务必须随生产轮次一起创建，不能脱离轮次单独生成。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generateMissingTasks(Long lotId) {
        throw new IllegalArgumentException(
                "工序任务必须随生产轮次创建，请检查生产批次启动状态"
        );
    }

    /**
     * 为工序任务分配设备
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignEquipment(Long taskId, Long equipmentId) {

        if (taskId == null || equipmentId == null) {
            throw new IllegalArgumentException(
                    "工序任务ID和设备ID不能为空"
            );
        }

        // 1. 普通查询任务，获取批次ID和轮次ID
        OperationTask originalTask =
                operationTaskMapper.findById(taskId);

        if (originalTask == null) {
            throw new IllegalArgumentException("工序任务不存在");
        }

        if (originalTask.getLotId() == null
                || originalTask.getRoundId() == null) {
            throw new IllegalStateException(
                    "工序任务未关联生产批次或生产轮次"
            );
        }

        // 2. 锁定生产批次
        ProductionLot lot =
                productionLotMapper.findByIdForUpdate(
                        originalTask.getLotId()
                );

        if (lot == null) {
            throw new IllegalArgumentException("生产批次不存在");
        }

        if (!"IN_PROGRESS".equals(lot.getStatus())) {
            throw new IllegalArgumentException(
                    "当前生产批次不处于生产中状态，无法分配设备"
            );
        }

        // 3. 锁定生产轮次
        ProductionRound round =
                productionRoundMapper.findByIdForUpdate(
                        originalTask.getRoundId()
                );

        if (round == null) {
            throw new IllegalArgumentException("生产轮次不存在");
        }

        if (!lot.getId().equals(round.getLotId())) {
            throw new IllegalStateException(
                    "工序任务与生产轮次关联异常"
            );
        }

        if (!"IN_PROGRESS".equals(round.getStatus())) {
            throw new IllegalArgumentException(
                    "当前生产轮次不处于执行状态，无法分配设备"
            );
        }

        // 4. 锁定工序任务
        OperationTask task =
                operationTaskMapper.findByIdForUpdate(taskId);

        if (task == null) {
            throw new IllegalArgumentException("工序任务不存在");
        }

        if (!lot.getId().equals(task.getLotId())
                || !round.getId().equals(task.getRoundId())) {
            throw new IllegalStateException(
                    "工序任务关联的批次或轮次发生变化"
            );
        }

        // 5. 只有已就绪的任务允许分配设备
        if (!"READY".equals(task.getStatus())) {
            throw new IllegalArgumentException(
                    "只有已就绪的工序任务允许分配设备"
            );
        }

        // 6. 查询生产批次所属工单
        WorkOrder workOrder =
                workOrderMapper.findById(lot.getWorkOrderId());

        if (workOrder == null) {
            throw new IllegalArgumentException(
                    "生产批次所属工单不存在"
            );
        }

        // 7. 检查设备是否已经被其他正在执行的任务使用
        int usingCount =
                operationTaskMapper.countInProgressByEquipmentId(
                        equipmentId,
                        taskId
                );

        if (usingCount > 0) {
            throw new IllegalArgumentException(
                    "该设备已经被其他正在执行的工序任务使用"
            );
        }

        // 8. 最后锁定设备
        Equipment equipment =
                equipmentMapper.findByIdForUpdate(equipmentId);

        if (equipment == null) {
            throw new IllegalArgumentException("设备不存在");
        }

        // 9. 设备必须处于空闲状态
        if (!"IDLE".equals(equipment.getStatus())) {
            throw new IllegalArgumentException(
                    "设备当前不是空闲状态，无法分配"
            );
        }

        // 10. 校验工单和设备是否属于同一条生产线
        Long workOrderLineId = workOrder.getProductionLineId();
        Long equipmentLineId = equipment.getProductionLineId();

        if (workOrderLineId == null || equipmentLineId == null) {
            throw new IllegalArgumentException(
                    "工单或设备尚未关联生产线，无法分配"
            );
        }

        if (!workOrderLineId.equals(equipmentLineId)) {
            throw new IllegalArgumentException(
                    "设备所属生产线与工单生产线不一致，无法分配"
            );
        }

        // 10.5 校验设备类型是否匹配工序要求（若工序指定了设备类型）
        ProcessStep step = processStepMapper.findById(task.getProcessStepId());
        if (step != null
                && step.getRequiredEquipmentType() != null
                && !step.getRequiredEquipmentType().isBlank()) {
            String requiredType = step.getRequiredEquipmentType().trim();
            String actualType = equipment.getEquipmentType() == null
                    ? ""
                    : equipment.getEquipmentType().trim();
            if (!requiredType.equalsIgnoreCase(actualType)) {
                throw new IllegalArgumentException(
                        "设备类型不匹配，当前工序要求：" + requiredType
                                + "，所选设备类型：" + (actualType.isEmpty() ? "未设置" : actualType)
                );
            }
        }

        // 11. 更新工序任务关联设备
        int result =
                operationTaskMapper.updateEquipment(taskId, equipmentId);

        if (result != 1) {
            throw new IllegalArgumentException("设备分配失败");
        }

        // 12. 将设备状态从 IDLE 更新为 RESERVED
        int statusResult = equipmentMapper.updateStatusIfIdle(
                equipmentId,
                "RESERVED"
        );

        if (statusResult != 1) {
            throw new IllegalArgumentException(
                    "设备状态已发生变化，分配失败，请刷新后重试"
            );
        }
    }
}
