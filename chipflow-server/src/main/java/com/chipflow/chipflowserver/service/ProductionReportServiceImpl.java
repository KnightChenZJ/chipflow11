
package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.dto.ProductionReportRequest;
import com.chipflow.chipflowserver.entity.*;
import com.chipflow.chipflowserver.mapper.*;
import com.chipflow.chipflowserver.service.ProductionReportService;
import com.chipflow.chipflowserver.service.ProductionRoundTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductionReportServiceImpl
        implements ProductionReportService {

    private final ProductionReportMapper productionReportMapper;
    private final OperationTaskMapper operationTaskMapper;
    private final EquipmentMapper equipmentMapper;
    private final ProductionLotMapper productionLotMapper;
    private final ProductionRoundMapper productionRoundMapper;
    private final WorkOrderMapper workOrderMapper;
    private final ProcessStepMapper processStepMapper;
    private final ProductionRoundTaskService productionRoundTaskService;
    private final ChipMapper chipMapper;

    /**
     * 开始执行工序任务
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startTask(Long taskId, Long operatorId) {

        if (operatorId == null) {
            throw new IllegalArgumentException("当前操作人员信息不存在");
        }

        LockedTaskContext context = lockTaskContext(taskId);
        OperationTask task = context.task;

        if (!"READY".equals(task.getStatus())) {
            throw new IllegalArgumentException("只有已就绪的任务才能开工");
        }

        if (task.getEquipmentId() == null) {
            throw new IllegalArgumentException("请先为工序任务分配设备");
        }

        // 必须等上一道工序完工
        OperationTask previousTask = findPreviousTask(task);

        if (previousTask != null
                && !"COMPLETED".equals(previousTask.getStatus())) {
            throw new IllegalArgumentException(
                    "上一道工序尚未完工，当前工序不能开工"
            );
        }

        // 锁定设备
        Equipment equipment =
                equipmentMapper.findByIdForUpdate(task.getEquipmentId());

        if (equipment == null) {
            throw new IllegalArgumentException("分配的设备不存在");
        }

        if (!"RESERVED".equals(equipment.getStatus())) {
            throw new IllegalArgumentException("设备当前状态不允许开工");
        }

        if (operationTaskMapper.startTask(taskId) != 1) {
            throw new IllegalStateException("工序任务开工失败");
        }

        if (equipmentMapper.updateStatusIfCurrent(
                equipment.getId(),
                "RESERVED",
                "RUNNING"
        ) != 1) {
            throw new IllegalStateException("设备状态更新失败");
        }
    }

    /**
     * 提交阶段生产报工
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitReport(
            ProductionReportRequest request,
            Long operatorId) {

        if (request == null) {
            throw new IllegalArgumentException("报工数据不能为空");
        }

        if (operatorId == null) {
            throw new IllegalArgumentException("当前操作人员信息不存在");
        }

        Long taskId = request.getOperationTaskId();

        if (taskId == null) {
            throw new IllegalArgumentException("工序任务不能为空");
        }

        // 按统一顺序锁定批次、轮次、任务
        LockedTaskContext context = lockTaskContext(taskId);
        OperationTask task = context.task;

        if (!"IN_PROGRESS".equals(task.getStatus())) {
            throw new IllegalArgumentException("只有执行中的任务才能报工");
        }

        if (task.getEquipmentId() == null) {
            throw new IllegalArgumentException("当前任务没有关联设备");
        }

        // 检查上一道工序
        OperationTask previousTask = findPreviousTask(task);

        if (previousTask != null) {

            if (!"COMPLETED".equals(previousTask.getStatus())) {
                throw new IllegalArgumentException(
                        "上一道工序尚未完工，不能进行当前工序报工"
                );
            }
        }

        List<String> passCodes = normalizeCodes(request.getPassChipCodes());
        List<String> failCodes = normalizeCodes(request.getFailChipCodes());
        int goodQty = passCodes.size();
        int defectQty = failCodes.size();
        int inputQty = goodQty + defectQty;
        int completedQty = inputQty;
        if (inputQty > 500) {
            throw new IllegalArgumentException("每次最多报工500颗芯片");
        }
        var uniqueCodes = new HashSet<String>();
        for (String code : concatCodes(passCodes, failCodes)) {
            if (!uniqueCodes.add(code.toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException("本次报工存在重复芯片编码：" + code);
            }
        }
        if (chipMapper.countTaskProcesses(taskId) != safe(task.getCompletedQty())
                || safe(task.getInputQty()) != safe(task.getCompletedQty())) {
            throw new IllegalArgumentException("该任务已有缺少单颗编码的历史报工，需先核对历史数据");
        }

        // 数量合法性检查
        if (inputQty <= 0) {
            throw new IllegalArgumentException(
                    "本次投入数量必须大于0"
            );
        }

        if (completedQty < 0 || goodQty < 0 || defectQty < 0) {
            throw new IllegalArgumentException("生产数量不能小于0");
        }

        if (completedQty > inputQty) {
            throw new IllegalArgumentException(
                    "本次完成数量不能大于本次投入数量"
            );
        }

        if (goodQty + defectQty != completedQty) {
            throw new IllegalArgumentException(
                    "合格数量与不良数量之和必须等于完成数量"
            );
        }

        // 后续工序累计投入不能超过上一道工序合格产出
        if (previousTask != null) {

            int previousGoodQty = safe(previousTask.getGoodQty());
            int currentInputQty = safe(task.getInputQty());

            if (currentInputQty + inputQty > previousGoodQty) {
                throw new IllegalArgumentException(
                        "当前工序累计投入不能超过上一道工序的合格产出，"
                                + "上一道合格产出："
                                + previousGoodQty
                                + "，当前已投入："
                                + currentInputQty
                                + "，本次最多可投入："
                                + Math.max(0, previousGoodQty - currentInputQty)
                );
            }
        }

        // 锁定设备
        Equipment equipment =
                equipmentMapper.findByIdForUpdate(task.getEquipmentId());

        if (equipment == null) {
            throw new IllegalArgumentException("关联设备不存在");
        }

        if (!"RUNNING".equals(equipment.getStatus())) {
            throw new IllegalArgumentException("设备当前不处于运行状态");
        }

        // 生成报工编号
        String reportCode = "PR"
                + LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
        )
                + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 6)
                .toUpperCase();

        // 创建本次阶段报工记录
        ProductionReport report = new ProductionReport();

        report.setReportCode(reportCode);
        report.setOperationTaskId(taskId);
        report.setOperatorId(operatorId);
        report.setEquipmentId(equipment.getId());
        report.setInputQty(inputQty);
        report.setCompletedQty(completedQty);
        report.setGoodQty(goodQty);
        report.setDefectQty(defectQty);
        report.setShiftCode(request.getShiftCode());
        report.setStartedAt(task.getActualStartAt());
        report.setEndedAt(null);
        report.setRemarks(request.getRemarks());

        // 累计工序任务生产数量
        if (operationTaskMapper.addReportQuantities(
                taskId,
                inputQty,
                completedQty,
                goodQty,
                defectQty
        ) != 1) {
            throw new IllegalStateException("生产数量更新失败");
        }

        // 保存本次报工历史
        if (productionReportMapper.insert(report) != 1) {
            throw new IllegalStateException("生产报工记录保存失败");
        }

        boolean lastStep = operationTaskMapper.findNextPendingTaskForUpdate(
                task.getLotId(), task.getRoundId(), task.getSequenceNo()) == null;
        saveChipResults(passCodes, "PASS", task, previousTask, report, operatorId, lastStep);
        saveChipResults(failCodes, "FAIL", task, previousTask, report, operatorId, lastStep);

        if (previousTask == null) {
            if (productionLotMapper.addInputQuantity(task.getLotId(), inputQty) != 1) {
                throw new IllegalStateException("批次投入数量更新失败");
            }
            ProductionRound round = context.round;
            round.setInputQty(safe(round.getInputQty()) + inputQty);
            if (productionRoundMapper.updateQuantities(round) != 1) {
                throw new IllegalStateException("轮次投入数量更新失败");
            }
            if (chipMapper.countByLot(task.getLotId()) > safe(context.lot.getInputQty()) + inputQty) {
                throw new IllegalArgumentException("芯片档案数量超过批次实际投入数量");
            }
        }
    }

    private List<String> normalizeCodes(List<String> codes) {
        if (codes == null) return List.of();
        List<String> result = new ArrayList<>();
        for (String raw : codes) {
            if (raw == null || raw.trim().isEmpty() || raw.trim().length() > 100) {
                throw new IllegalArgumentException("芯片编码不能为空且不能超过100个字符");
            }
            result.add(raw.trim());
        }
        return result;
    }

    private List<String> concatCodes(List<String> first, List<String> second) {
        List<String> all = new ArrayList<>(first);
        all.addAll(second);
        return all;
    }

    private void saveChipResults(List<String> codes, String result, OperationTask task,
            OperationTask previous, ProductionReport report, Long operatorId, boolean lastStep) {
        for (String code : codes) {
            Chip chip = chipMapper.findByCode(code);
            if (chip == null) {
                if (previous != null) {
                    throw new IllegalArgumentException("芯片未经过上一道工序：" + code);
                }
                chipMapper.insert(code, task.getLotId());
                chip = chipMapper.findByCode(code);
            }
            if (!task.getLotId().equals(chip.getLotId())) {
                throw new IllegalArgumentException("芯片不属于当前批次：" + code);
            }
            if (chipMapper.hasProcess(chip.getId(), task.getId()) != 0
                    || (previous == null && chipMapper.countProcesses(chip.getId()) != 0)) {
                throw new IllegalArgumentException("芯片已报工，不能重复投入：" + code);
            }
            if (previous != null && chipMapper.hasPass(chip.getId(), previous.getId()) == 0) {
                throw new IllegalArgumentException("芯片未在上一道工序合格：" + code);
            }
            chipMapper.insertProcess(chip.getId(), task.getId(), report.getId(),
                    task.getProcessStepId(), task.getEquipmentId(), operatorId, result,
                    task.getActualStartAt(), report.getRemarks());
            String status = "FAIL".equals(result) ? "FAILED" : lastStep ? "COMPLETED" : "IN_PROGRESS";
            chipMapper.updateProgress(chip.getId(), status, task.getProcessStepId());
        }
    }

    /**
     * 确认工序完工
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeTask(Long taskId, Long operatorId) {

        if (taskId == null) {
            throw new IllegalArgumentException("工序任务不能为空");
        }

        if (operatorId == null) {
            throw new IllegalArgumentException("当前操作人员信息不存在");
        }

        // 按统一顺序锁定批次、轮次、任务
        LockedTaskContext context = lockTaskContext(taskId);
        OperationTask task = context.task;

        if (!"IN_PROGRESS".equals(task.getStatus())) {
            throw new IllegalArgumentException("只有执行中的任务才能完工");
        }

        if (task.getEquipmentId() == null) {
            throw new IllegalArgumentException("当前任务没有关联设备");
        }

        // 检查上一道工序
        OperationTask previousTask = findPreviousTask(task);

        if (previousTask != null) {

            if (!"COMPLETED".equals(previousTask.getStatus())) {
                throw new IllegalArgumentException(
                        "上一道工序尚未完工，当前工序不能完工"
                );
            }

            int previousGoodQty = safe(previousTask.getGoodQty());
            int currentInputQty = safe(task.getInputQty());

            // 必须处理完上一道工序的全部合格产出
            if (currentInputQty != previousGoodQty) {
                throw new IllegalArgumentException(
                        "当前工序尚未处理完上一道工序的全部合格品，"
                                + "上一道合格产出："
                                + previousGoodQty
                                + "，当前累计投入："
                                + currentInputQty
                );
            }
        }

        // 检查累计生产数量
        int inputQty = safe(task.getInputQty());
        int completedQty = safe(task.getCompletedQty());
        int goodQty = safe(task.getGoodQty());
        int defectQty = safe(task.getDefectQty());

        if (inputQty <= 0 || completedQty <= 0) {
            throw new IllegalArgumentException(
                    "尚无有效生产数量，不能确认完工"
            );
        }

        if (completedQty > inputQty) {
            throw new IllegalArgumentException(
                    "累计完成数量不能大于累计投入数量"
            );
        }

        if (completedQty != inputQty || chipMapper.countTaskProcesses(taskId) != completedQty) {
            throw new IllegalArgumentException("请完成全部投入芯片的单颗结果登记后再确认完工");
        }

        if (goodQty + defectQty != completedQty) {
            throw new IllegalArgumentException(
                    "累计合格数量与不良数量之和必须等于累计完成数量"
            );
        }

        // 查询当前轮次下一道待处理工序
        OperationTask nextTask =
                operationTaskMapper.findNextPendingTaskForUpdate(
                        task.getLotId(),
                        task.getRoundId(),
                        task.getSequenceNo()
                );


        // 锁定设备
        Equipment equipment =
                equipmentMapper.findByIdForUpdate(task.getEquipmentId());

        if (equipment == null) {
            throw new IllegalArgumentException("关联设备不存在");
        }

        if (!"RUNNING".equals(equipment.getStatus())) {
            throw new IllegalArgumentException("设备当前不处于运行状态");
        }

        // 当前任务完工
        if (operationTaskMapper.completeTask(taskId) != 1) {
            throw new IllegalStateException("工序任务完工失败");
        }

        // 释放设备
        if (equipmentMapper.updateStatusIfCurrent(
                equipment.getId(),
                "RUNNING",
                "IDLE"
        ) != 1) {
            throw new IllegalStateException("设备释放失败");
        }

        // 如果存在下一道工序，更新计划数量并放行
        if (nextTask != null) {

            if (goodQty == 0) {
                operationTaskMapper.skipRemaining(task.getLotId(), task.getRoundId(), task.getSequenceNo());
                completeRoundAndUpdateLot(context);
                return;
            }

            if (!"PENDING".equals(nextTask.getStatus())) {
                throw new IllegalStateException(
                        "下一道工序状态异常，无法放行"
                );
            }

            if (operationTaskMapper.updatePlannedQtyAndReady(
                    nextTask.getId(),
                    goodQty
            ) != 1) {
                throw new IllegalStateException(
                        "下一道工序计划数量更新或就绪失败"
                );
            }

            return;
        }

        // 没有下一道工序，说明当前是本轮最后一道工序
        completeRoundAndUpdateLot(context);
    }



    /**
     * 完成本轮汇总，并判断批次是否需要补产
     */
    private void completeRoundAndUpdateLot(
            LockedTaskContext context) {

        ProductionLot lot = context.lot;
        ProductionRound round = context.round;

        Long lotId = lot.getId();
        Long roundId = round.getId();
        Long workOrderId = lot.getWorkOrderId();

        if (workOrderId == null) {
            throw new IllegalStateException("生产批次未关联所属工单");
        }

        // 检查当前轮次是否所有任务都已完成
        int uncompletedCount =
                operationTaskMapper.countUncompletedByLotIdAndRoundId(
                        lotId,
                        roundId
                );

        if (uncompletedCount != 0) {
            throw new IllegalStateException(
                    "当前轮次仍存在未完成的工序任务"
            );
        }

        List<OperationTask> tasks =
                operationTaskMapper.findByLotIdAndRoundId(
                        lotId,
                        roundId
                );

        if (tasks == null || tasks.isEmpty()) {
            throw new IllegalStateException("当前轮次没有工序任务");
        }

        OperationTask firstTask = tasks.get(0);
        OperationTask lastTask = tasks.get(tasks.size() - 1);

        int roundInputQty = safe(firstTask.getInputQty());
        int roundCompletedQty = safe(lastTask.getCompletedQty());
        int roundGoodQty = safe(lastTask.getGoodQty());
        int accountedInputQty = safe(round.getInputQty());

        int roundDefectQty = 0;

        for (OperationTask item : tasks) {
            roundDefectQty += safe(item.getDefectQty());
        }

        // 更新轮次汇总
        round.setInputQty(roundInputQty);
        round.setCompletedQty(roundCompletedQty);
        round.setGoodQty(roundGoodQty);
        round.setDefectQty(roundDefectQty);

        if (productionRoundMapper.updateQuantities(round) != 1) {
            throw new IllegalStateException("生产轮次数量汇总失败");
        }

        if (productionRoundMapper.completeRound(roundId) != 1) {
            throw new IllegalStateException("生产轮次完工失败");
        }

        // 累加批次实际生产数量
        lot.setInputQty(safe(lot.getInputQty()) + roundInputQty - accountedInputQty);
        lot.setCompletedQty(safe(lot.getCompletedQty()) + roundCompletedQty);
        lot.setGoodQty(safe(lot.getGoodQty()) + roundGoodQty);
        lot.setDefectQty(safe(lot.getDefectQty()) + roundDefectQty);

        if (productionLotMapper.updateProductionQuantities(lot) != 1) {
            throw new IllegalStateException("生产批次数量汇总失败");
        }

        int plannedQty = safe(lot.getPlannedQty());
        int accumulatedGoodQty = safe(lot.getGoodQty());

        // 达到或超过计划数量，批次完成
        if (accumulatedGoodQty >= plannedQty) {

            if (productionLotMapper.completeProduction(lotId) != 1) {
                throw new IllegalStateException("生产批次完工失败");
            }

            // 批次完工后，重新汇总所属工单
            if (workOrderMapper.syncProductionSummary(lot.getWorkOrderId()) != 1) {
                throw new IllegalStateException("工单生产汇总同步失败");
            }

            return;
        }

        // 尚未达到计划数量，创建下一轮完整工序任务
        int remainingQty = plannedQty - accumulatedGoodQty;

        Integer maxRoundNo = productionRoundMapper.findMaxRoundNo(lotId);
        int nextRoundNo = (maxRoundNo == null ? 0 : maxRoundNo) + 1;

        WorkOrder workOrder = workOrderMapper.findById(workOrderId);

        if (workOrder == null) {
            throw new IllegalStateException("生产批次所属工单不存在");
        }

        if (workOrder.getRouteVersionId() == null) {
            throw new IllegalStateException("生产工单未绑定工艺路线版本");
        }

        List<ProcessStep> steps =
                processStepMapper.findByRouteVersionId(
                        workOrder.getRouteVersionId()
                );

        if (steps == null || steps.isEmpty()) {
            throw new IllegalStateException("工艺路线没有配置工序");
        }

        productionRoundTaskService.createRoundWithTasks(
                lotId,
                nextRoundNo,
                remainingQty,
                steps
        );

        // 创建下一轮任务后，同步所属工单的生产汇总
        if (workOrderMapper.syncProductionSummary(lot.getWorkOrderId()) != 1) {
            throw new IllegalStateException("工单生产汇总同步失败");
        }

        // 本轮未达标也同步工单数量，确保列表和详情及时更新
        if (workOrderMapper.syncProductionSummary(workOrderId) != 1) {
            throw new IllegalStateException("工单生产数量同步失败");
        }
    }



    /**
     * 按统一顺序锁定批次、轮次、任务
     */
    private LockedTaskContext lockTaskContext(Long taskId) {

        if (taskId == null) {
            throw new IllegalArgumentException("工序任务不能为空");
        }

        // 先普通查询，获取批次ID和轮次ID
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

        // 第一层：锁定批次
        ProductionLot lot =
                productionLotMapper.findByIdForUpdate(
                        originalTask.getLotId()
                );

        if (lot == null) {
            throw new IllegalArgumentException("生产批次不存在");
        }

        if (!"IN_PROGRESS".equals(lot.getStatus())) {
            throw new IllegalArgumentException(
                    "当前生产批次不处于生产中状态"
            );
        }

        // 第二层：锁定轮次
        ProductionRound round =
                productionRoundMapper.findByIdForUpdate(
                        originalTask.getRoundId()
                );

        if (round == null) {
            throw new IllegalArgumentException("生产轮次不存在");
        }

        if (!lot.getId().equals(round.getLotId())) {
            throw new IllegalStateException("工序任务与生产轮次关联异常");
        }

        if (!"IN_PROGRESS".equals(round.getStatus())) {
            throw new IllegalArgumentException(
                    "当前生产轮次不处于执行状态"
            );
        }

        // 第三层：锁定工序任务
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

        return new LockedTaskContext(lot, round, task);
    }

    /**
     * 查询当前任务的上一道工序
     */
    private OperationTask findPreviousTask(OperationTask task) {

        return operationTaskMapper.findPreviousTask(
                task.getLotId(),
                task.getRoundId(),
                task.getSequenceNo()
        );
    }

    /**
     * 空值安全转换
     */
    private int safe(Integer value) {
        return value == null ? 0 : value;
    }

    /**
     * 保存当前操作锁定的对象
     */
    private static class LockedTaskContext {

        private final ProductionLot lot;
        private final ProductionRound round;
        private final OperationTask task;

        private LockedTaskContext(
                ProductionLot lot,
                ProductionRound round,
                OperationTask task) {
            this.lot = lot;
            this.round = round;
            this.task = task;
        }
    }

    /**
     * 查询全部生产报工记录
     */
    @Override
    public List<ProductionReport> findAll() {
        return productionReportMapper.findAll();
    }

    /**
     * 根据工序任务查询报工记录
     */
    @Override
    public List<ProductionReport> findByTaskId(Long taskId) {
        return productionReportMapper.findByTaskId(taskId);
    }
}
