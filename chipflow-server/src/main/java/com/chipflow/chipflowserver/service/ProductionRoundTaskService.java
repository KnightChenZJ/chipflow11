
package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.entity.OperationTask;
import com.chipflow.chipflowserver.entity.ProcessStep;
import com.chipflow.chipflowserver.entity.ProductionRound;
import com.chipflow.chipflowserver.mapper.OperationTaskMapper;
import com.chipflow.chipflowserver.mapper.ProductionRoundMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductionRoundTaskService {

    private final ProductionRoundMapper productionRoundMapper;
    private final OperationTaskMapper operationTaskMapper;

    /**
     * 创建一个生产轮次及其完整工序任务组。
     *
     * 第一条工序 READY，其余工序 PENDING。
     * 后续工序的计划数量将在上一道工序完工时更新。
     */
    @Transactional(rollbackFor = Exception.class)
    public ProductionRound createRoundWithTasks(
            Long lotId,
            Integer roundNo,
            Integer plannedQty,
            List<ProcessStep> steps) {

        if (lotId == null || roundNo == null || roundNo <= 0) {
            throw new IllegalArgumentException("批次ID或轮次编号不合法");
        }

        if (plannedQty == null || plannedQty <= 0) {
            throw new IllegalArgumentException("轮次计划数量必须大于0");
        }

        if (steps == null || steps.isEmpty()) {
            throw new IllegalArgumentException("工艺路线没有配置工序");
        }

        // 1. 创建轮次
        ProductionRound round = new ProductionRound();

        round.setLotId(lotId);
        round.setRoundNo(roundNo);
        round.setStatus("PENDING");
        round.setPlannedQty(plannedQty);
        round.setInputQty(0);
        round.setCompletedQty(0);
        round.setGoodQty(0);
        round.setDefectQty(0);

        if (productionRoundMapper.insert(round) != 1
                || round.getId() == null) {
            throw new IllegalStateException("生产轮次创建失败");
        }

        // 2. 启动轮次
        if (productionRoundMapper.startRound(round.getId()) != 1) {
            throw new IllegalStateException("生产轮次启动失败");
        }

        // 3. 按工艺路线顺序创建完整工序任务
        for (int i = 0; i < steps.size(); i++) {

            ProcessStep step = steps.get(i);

            OperationTask task = new OperationTask();

            task.setTaskCode(generateTaskCode());
            task.setLotId(lotId);
            task.setRoundId(round.getId());
            task.setProcessStepId(step.getId());
            task.setSequenceNo(step.getSequenceNo());

            // 初始计划数量统一使用本轮目标数量。
            // 后续工序放行时再更新为上一道工序的合格产出。
            task.setPlannedQty(plannedQty);

            task.setInputQty(0);
            task.setCompletedQty(0);
            task.setGoodQty(0);
            task.setDefectQty(0);

            // 只有第一道工序可以立即开工
            task.setStatus(i == 0 ? "READY" : "PENDING");

            if (operationTaskMapper.insert(task) != 1) {
                throw new IllegalStateException(
                        "工序任务创建失败：" + step.getStepName()
                );
            }
        }

        return round;
    }

    /**
     * 生成工序任务编号
     */
    private String generateTaskCode() {
        return "TASK"
                + System.currentTimeMillis()
                + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 6)
                .toUpperCase();
    }
}
