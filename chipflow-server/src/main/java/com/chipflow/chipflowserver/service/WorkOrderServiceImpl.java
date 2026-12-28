
package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.dto.WorkOrderCreateDTO;
import com.chipflow.chipflowserver.dto.WorkOrderUpdateDTO;
import com.chipflow.chipflowserver.entity.ProcessRoute;
import com.chipflow.chipflowserver.entity.ProcessRouteVersion;
import com.chipflow.chipflowserver.entity.Product;
import com.chipflow.chipflowserver.entity.WorkOrder;
import com.chipflow.chipflowserver.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WorkOrderServiceImpl implements WorkOrderService {
    private final ProductionLotMapper productionLotMapper;

    private final WorkOrderMapper workOrderMapper;
    private final ProductMapper productMapper;
    private final ProcessRouteMapper processRouteMapper;
    private final ProcessRouteVersionMapper processRouteVersionMapper;

    @Override
    public List<WorkOrder> findAll() {
        return workOrderMapper.findAll();
    }

    @Override
    public WorkOrder findById(Long id) {

        WorkOrder workOrder = workOrderMapper.findById(id);

        if (workOrder == null) {
            throw new IllegalArgumentException("生产工单不存在");
        }

        return workOrder;
    }

    /**
     * 创建工单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkOrder create(WorkOrderCreateDTO dto) {


        Long routeId = validateRelations(
                dto.getProductId(),
                dto.getRouteVersionId(),
                dto.getProductionLineId(),
                dto.getPlannedStartAt()
        );

        validatePlanTime(
                dto.getPlannedStartAt(),
                dto.getPlannedEndAt()
        );

        WorkOrder workOrder = new WorkOrder();

        workOrder.setOrderCode(generateOrderCode());
        workOrder.setProductId(dto.getProductId());
        workOrder.setRouteId(routeId);
        workOrder.setRouteVersionId(dto.getRouteVersionId());
        workOrder.setProductionLineId(dto.getProductionLineId());
        workOrder.setPlannedQty(dto.getPlannedQty());

        workOrder.setInputQty(0);
        workOrder.setCompletedQty(0);
        workOrder.setGoodQty(0);
        workOrder.setDefectQty(0);

        workOrder.setPlannedStartAt(dto.getPlannedStartAt());
        workOrder.setPlannedEndAt(dto.getPlannedEndAt());

        workOrder.setStatus("CREATED");
        workOrder.setDescription(dto.getDescription());

        workOrderMapper.insert(workOrder);

        return findById(workOrder.getId());
    }

    /**
     * 修改待生产工单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkOrder update(Long id, WorkOrderUpdateDTO dto) {

        WorkOrder existing = workOrderMapper.findByIdForUpdate(id);

        if (existing == null) {
            throw new IllegalArgumentException("生产工单不存在");
        }

        if (!"CREATED".equals(existing.getStatus())) {
            throw new IllegalArgumentException(
                    "只有待生产状态的工单才能修改"
            );
        }
        // 已经创建生产批次的工单，不允许更换工艺路线版本
        if (!existing.getRouteVersionId().equals(dto.getRouteVersionId())) {

            int lotCount = productionLotMapper.countByWorkOrderId(id);

            if (lotCount > 0) {
                throw new IllegalArgumentException(
                        "工单已经创建生产批次，不能更换工艺路线版本"
                );
            }
        }

        Long routeId = validateRelations(
                dto.getProductId(),
                dto.getRouteVersionId(),
                dto.getProductionLineId(),
                dto.getPlannedStartAt()
        );

        validatePlanTime(
                dto.getPlannedStartAt(),
                dto.getPlannedEndAt()
        );

        existing.setProductId(dto.getProductId());
        existing.setRouteId(routeId);
        existing.setRouteVersionId(dto.getRouteVersionId());
        existing.setProductionLineId(dto.getProductionLineId());
        existing.setPlannedQty(dto.getPlannedQty());
        existing.setPlannedStartAt(dto.getPlannedStartAt());
        existing.setPlannedEndAt(dto.getPlannedEndAt());
        existing.setDescription(dto.getDescription());

        int rows = workOrderMapper.update(existing);

        if (rows != 1) {
            throw new IllegalArgumentException(
                    "工单修改失败，工单状态可能已经发生变化"
            );
        }

        return findById(id);
    }

    /**
     * 开始生产
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startProduction(Long id) {

        findById(id);

        int rows = workOrderMapper.startProduction(id);

        if (rows != 1) {
            throw new IllegalArgumentException(
                    "只有待生产状态的工单才能开始生产"
            );
        }
    }

    /**
     * 取消工单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id) {

        WorkOrder existing = workOrderMapper.findByIdForUpdate(id);

        if (existing == null) {
            throw new IllegalArgumentException("生产工单不存在");
        }

        if (!"CREATED".equals(existing.getStatus())) {
            throw new IllegalArgumentException(
                    "只有待生产状态的工单才能取消"
            );
        }

        if (productionLotMapper.countByWorkOrderId(id) > 0) {
            throw new IllegalArgumentException(
                    "工单下已创建生产批次，不能取消，请先处理相关批次"
            );
        }

        int rows = workOrderMapper.cancel(id);

        if (rows != 1) {
            throw new IllegalArgumentException(
                    "只有待生产状态的工单才能取消"
            );
        }
    }

    /**
     * 校验关联数据
     */
    private Long validateRelations(
            Long productId,
            Long routeVersionId,
            Long productionLineId,
            LocalDateTime plannedStartAt
    ){

        Product product = productMapper.findById(productId);

        if (product == null) {
            throw new IllegalArgumentException("所选产品不存在");
        }

        if (product.getStatus() == null ||
                product.getStatus() != 1) {
            throw new IllegalArgumentException("所选产品已停用");
        }

        ProcessRouteVersion version =
                processRouteVersionMapper.findById(routeVersionId);

        if (version == null) {
            throw new IllegalArgumentException("工艺路线版本不存在");
        }

        if (!"RELEASED".equals(version.getStatus())) {
            throw new IllegalArgumentException(
                    "只能选择已发布的工艺路线版本"
            );
        }
        validateVersionEffectiveTime(version, plannedStartAt);

        ProcessRoute route =
                processRouteMapper.findById(version.getRouteId());

        if (route == null) {
            throw new IllegalArgumentException("工艺路线不存在");
        }

        if (route.getStatus() == null ||
                route.getStatus() != 1) {
            throw new IllegalArgumentException("工艺路线已停用");
        }

        if (!productId.equals(route.getProductId())) {
            throw new IllegalArgumentException(
                    "所选产品与工艺路线所属产品不一致"
            );
        }

        if (workOrderMapper.countActiveProductionLineById(
                productionLineId) == 0) {
            throw new IllegalArgumentException(
                    "所选生产线不存在或已经停用"
            );
        }

        return route.getId();
    }

    /**
     * 校验计划时间
     */
    private void validatePlanTime(
            LocalDateTime start,
            LocalDateTime end
    ) {
        if (start != null && end != null && end.isBefore(start)) {
            throw new IllegalArgumentException(
                    "计划结束时间不能早于计划开始时间"
            );
        }
    }

    /**
     * 生成工单编号
     */
    private String generateOrderCode() {

        String time = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
        );

        String random = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 6)
                .toUpperCase();

        return "WO" + time + random;
    }
    private void validateVersionEffectiveTime(
            ProcessRouteVersion version,
            LocalDateTime plannedStartAt
    ) {
        if (plannedStartAt == null) {
            throw new IllegalArgumentException("计划开始时间不能为空");
        }

        if (version.getEffectiveFrom() == null) {
            throw new IllegalArgumentException("工艺路线版本缺少生效时间");
        }

        if (plannedStartAt.isBefore(version.getEffectiveFrom())) {
            throw new IllegalArgumentException("工艺路线版本尚未生效");
        }

        if (version.getEffectiveTo() != null
                && !plannedStartAt.isBefore(version.getEffectiveTo())) {
            throw new IllegalArgumentException("工艺路线版本已过生效期限");
        }
    }
}
