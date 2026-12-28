package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.dto.ProductionLotCreateDTO;
import com.chipflow.chipflowserver.dto.ProductionLotUpdateDTO;
import com.chipflow.chipflowserver.entity.OperationTask;
import com.chipflow.chipflowserver.entity.ProcessStep;
import com.chipflow.chipflowserver.entity.ProductionLot;
import com.chipflow.chipflowserver.entity.WorkOrder;
import com.chipflow.chipflowserver.mapper.OperationTaskMapper;
import com.chipflow.chipflowserver.mapper.ProcessStepMapper;
import com.chipflow.chipflowserver.mapper.ProductionLotMapper;
import com.chipflow.chipflowserver.mapper.WorkOrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class ProductionLotServiceImpl implements ProductionLotService {

    private final ProductionLotMapper productionLotMapper;
    private final WorkOrderMapper workOrderMapper;
    private final OperationTaskMapper operationTaskMapper;
    private final ProcessStepMapper processStepMapper;

    @Override
    public List<ProductionLot> findAll() {
        return productionLotMapper.findAll();
    }

    @Override
    public List<ProductionLot> findByWorkOrderId(Long workOrderId) {
        return productionLotMapper.findByWorkOrderId(workOrderId);
    }

    @Override
    public ProductionLot findById(Long id) {
        ProductionLot lot = productionLotMapper.findById(id);

        if (lot == null) {
            throw new IllegalArgumentException("生产批次不存在");
        }

        return lot;
    }

    /**
     * 创建生产批次
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductionLot create(ProductionLotCreateDTO dto) {

        // 1. 锁定工单记录
        WorkOrder workOrder =
                workOrderMapper.findByIdForUpdate(dto.getWorkOrderId());

        if (workOrder == null) {
            throw new IllegalArgumentException("生产工单不存在");
        }

        // 2. 检查工单状态
        if (!"CREATED".equals(workOrder.getStatus())
                && !"IN_PROGRESS".equals(workOrder.getStatus())) {
            throw new IllegalArgumentException(
                    "当前工单状态不允许创建生产批次"
            );
        }

        // 3. 统计当前工单已分配的批次计划数量
        Integer allocatedQty =
                productionLotMapper.sumPlannedQtyByWorkOrderId(
                        dto.getWorkOrderId()
                );

        if (allocatedQty == null) {
            allocatedQty = 0;
        }

        // 4. 计算剩余可分配数量
        int remainingQty = workOrder.getPlannedQty() - allocatedQty;

        if (dto.getPlannedQty() > remainingQty) {
            throw new IllegalArgumentException(
                    "批次计划数量超过工单剩余可分配数量，当前剩余："
                            + remainingQty
            );
        }

        // 5. 生成批次编号
        ProductionLot lot = new ProductionLot();

        lot.setLotCode(generateLotCode());
        lot.setWorkOrderId(dto.getWorkOrderId());
        lot.setPlannedQty(dto.getPlannedQty());
        lot.setInputQty(0);
        lot.setCompletedQty(0);
        lot.setGoodQty(0);
        lot.setDefectQty(0);
        lot.setStatus("CREATED");

        // 6. 写入数据库
        int result = productionLotMapper.insert(lot);

        if (result != 1) {
            throw new IllegalArgumentException("生产批次创建失败");
        }

        return findById(lot.getId());
    }

    /**
     * 修改待生产批次
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductionLot update(
            Long id,
            ProductionLotUpdateDTO dto
    ) {
        ProductionLot lot = findById(id);

        if (!"CREATED".equals(lot.getStatus())) {
            throw new IllegalArgumentException(
                    "只有待生产批次可以修改"
            );
        }

        // 锁定工单，防止修改批次计划数量时发生超额分配
        WorkOrder workOrder =
                workOrderMapper.findByIdForUpdate(lot.getWorkOrderId());

        if (workOrder == null) {
            throw new IllegalArgumentException("所属生产工单不存在");
        }

        if (!"CREATED".equals(workOrder.getStatus())
                && !"IN_PROGRESS".equals(workOrder.getStatus())) {
            throw new IllegalArgumentException(
                    "当前工单状态不允许修改批次"
            );
        }

        Integer allocatedQty =
                productionLotMapper.sumPlannedQtyByWorkOrderId(
                        lot.getWorkOrderId()
                );

        if (allocatedQty == null) {
            allocatedQty = 0;
        }

        // 扣除当前批次原来的计划数量
        int remainingQty =
                workOrder.getPlannedQty()
                        - allocatedQty
                        + lot.getPlannedQty();

        if (dto.getPlannedQty() > remainingQty) {
            throw new IllegalArgumentException(
                    "修改后的批次计划数量超过工单剩余可分配数量，当前最多可设置："
                            + remainingQty
            );
        }

        lot.setPlannedQty(dto.getPlannedQty());

        int result = productionLotMapper.update(lot);

        if (result != 1) {
            throw new IllegalArgumentException("生产批次修改失败");
        }

        return findById(id);
    }

    /**
     * 启动生产并自动生成工序任务
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startProduction(Long id) {

        // 1. 锁定并查询生产批次
        ProductionLot lot = productionLotMapper.findByIdForUpdate(id);

        if (lot == null) {
            throw new IllegalArgumentException("生产批次不存在");
        }

        if (!"CREATED".equals(lot.getStatus())) {
            throw new IllegalArgumentException(
                    "只有待生产批次可以启动"
            );
        }

        // 2. 锁定并校验所属生产工单状态
        WorkOrder workOrder =
                workOrderMapper.findByIdForUpdate(lot.getWorkOrderId());

        if (workOrder == null) {
            throw new IllegalArgumentException(
                    "生产批次所属工单不存在"
            );
        }

        if (!"CREATED".equals(workOrder.getStatus())
                && !"IN_PROGRESS".equals(workOrder.getStatus())) {
            throw new IllegalArgumentException(
                    "所属工单当前状态（" + workOrder.getStatus() + "）不允许启动生产批次"
            );
        }

        // 3. 检查工艺路线版本
        if (workOrder.getRouteVersionId() == null) {
            throw new IllegalArgumentException(
                    "生产工单未绑定工艺路线版本"
            );
        }

        // 4. 查询工艺路线下的全部工序
        List<ProcessStep> steps =
                processStepMapper.findByRouteVersionId(
                        workOrder.getRouteVersionId()
                );

        if (steps == null || steps.isEmpty()) {
            throw new IllegalArgumentException(
                    "当前工艺路线版本没有配置工序，无法启动生产"
            );
        }

        // 5. 防止重复生成工序任务
        int taskCount = operationTaskMapper.countByLotId(id);

        if (taskCount > 0) {
            throw new IllegalArgumentException(
                    "该生产批次已经生成工序任务，不能重复生成"
            );
        }

        // 6. 按工序顺序生成任务
        for (int i = 0; i < steps.size(); i++) {

            ProcessStep step = steps.get(i);

            OperationTask task = new OperationTask();

            task.setTaskCode(generateTaskCode());
            task.setLotId(lot.getId());
            task.setProcessStepId(step.getId());
            task.setSequenceNo(step.getSequenceNo());

            // 每道工序的计划处理数量等于批次计划数量
            task.setPlannedQty(lot.getPlannedQty());

            task.setInputQty(0);
            task.setCompletedQty(0);
            task.setGoodQty(0);
            task.setDefectQty(0);

            // 第一条工序可执行，其余等待前序工序
            task.setStatus(i == 0 ? "READY" : "PENDING");

            int result = operationTaskMapper.insert(task);

            if (result != 1) {
                throw new IllegalArgumentException(
                        "工序任务生成失败：" + step.getStepName()
                );
            }
        }

        // 7. 更新生产批次状态
        int result = productionLotMapper.startProduction(id);

        if (result != 1) {
            throw new IllegalArgumentException(
                    "批次启动失败，可能已经被其他操作修改"
            );
        }

        // 8. 若所属工单仍为待生产状态，同步联动为生产中
        if ("CREATED".equals(workOrder.getStatus())) {
            workOrderMapper.startProduction(workOrder.getId());
        }
    }

    /**
     * 暂停生产（同步暂停批次下活跃的工序任务）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void hold(Long id) {
        ProductionLot lot = productionLotMapper.findByIdForUpdate(id);

        if (lot == null) {
            throw new IllegalArgumentException("生产批次不存在");
        }

        int result = productionLotMapper.hold(id);

        if (result != 1) {
            throw new IllegalArgumentException(
                    "只有生产中的批次可以暂停"
            );
        }

        operationTaskMapper.holdActiveTasksByLotId(id);
    }

    /**
     * 恢复生产（同步恢复批次下已暂停的工序任务）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resume(Long id) {
        ProductionLot lot = productionLotMapper.findByIdForUpdate(id);

        if (lot == null) {
            throw new IllegalArgumentException("生产批次不存在");
        }

        int result = productionLotMapper.resume(id);

        if (result != 1) {
            throw new IllegalArgumentException(
                    "只有暂停中的批次可以恢复"
            );
        }

        operationTaskMapper.resumeHeldTasksByLotId(id);
    }

    /**
     * 删除生产批次
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {

        // 1. 锁定并查询批次
        ProductionLot lot = productionLotMapper.findByIdForUpdate(id);

        if (lot == null) {
            throw new IllegalArgumentException("生产批次不存在");
        }

        // 2. 只有待生产批次允许删除
        if (!"CREATED".equals(lot.getStatus())) {
            throw new IllegalArgumentException(
                    "只有待生产状态的批次可以删除"
            );
        }

        // 3. 执行删除
        int result = productionLotMapper.delete(id);

        if (result != 1) {
            throw new IllegalArgumentException(
                    "生产批次删除失败，批次状态可能已经发生变化"
            );
        }
    }

    /**
     * 生成批次编号
     */
    private String generateLotCode() {
        return "LOT"
                + System.currentTimeMillis()
                + UUID.randomUUID()
                .toString()
                .substring(0, 6)
                .toUpperCase();
    }
    /**
     * 生成工序任务编号
     */
    private String generateTaskCode() {
        return "TASK"
                + System.currentTimeMillis()
                + UUID.randomUUID()
                .toString()
                .substring(0, 6)
                .toUpperCase();
    }
}