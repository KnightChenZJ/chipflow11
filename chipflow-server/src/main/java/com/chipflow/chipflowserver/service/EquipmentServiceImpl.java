
package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.entity.Equipment;
import com.chipflow.chipflowserver.entity.EquipmentMaintenance;
import com.chipflow.chipflowserver.mapper.EquipmentMapper;
import com.chipflow.chipflowserver.mapper.EquipmentMaintenanceMapper;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EquipmentServiceImpl implements EquipmentService {

    private final EquipmentMapper equipmentMapper;
    private final EquipmentMaintenanceMapper maintenanceMapper;

    public EquipmentServiceImpl(
            EquipmentMapper equipmentMapper,
            EquipmentMaintenanceMapper maintenanceMapper) {
        this.equipmentMapper = equipmentMapper;
        this.maintenanceMapper = maintenanceMapper;
    }

    @Override
    public List<Equipment> findAll() {
        return equipmentMapper.findAll();
    }

    @Override
    public Equipment findById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("设备ID不合法");
        }

        Equipment equipment = equipmentMapper.findById(id);

        if (equipment == null) {
            throw new IllegalArgumentException("设备不存在");
        }

        return equipment;
    }

    /**
     * 新增设备：初始状态强制为 IDLE
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(Equipment equipment) {

        if (equipment == null) {
            throw new IllegalArgumentException("设备信息不能为空");
        }

        String code = equipment.getEquipmentCode();
        String name = equipment.getEquipmentName();

        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("设备编号不能为空");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("设备名称不能为空");
        }

        code = code.trim();

        if (equipmentMapper.findByEquipmentCode(code) != null) {
            throw new IllegalArgumentException("设备编号已经存在");
        }

        equipment.setEquipmentCode(code);
        equipment.setEquipmentName(name.trim());

        // 不接受前端指定初始状态
        equipment.setStatus("IDLE");

        equipmentMapper.insert(equipment);
    }



    /**
     * 删除设备
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {

        findById(id);

        int taskCount = equipmentMapper.countByEquipmentId(id);

        if (taskCount > 0) {
            throw new IllegalArgumentException(
                    "该设备已经关联工序任务，不能删除"
            );
        }

        int rows = equipmentMapper.deleteById(id);

        if (rows != 1) {
            throw new IllegalArgumentException("设备删除失败");
        }
    }

    /**
     * 发起设备维护
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startMaintenance(
            Long equipmentId,
            String maintenanceType,
            String maintenanceReason,
            String maintenanceContent,
            Long maintenanceBy) {

        if (maintenanceType == null || maintenanceType.trim().isEmpty()) {
            throw new IllegalArgumentException("维护类型不能为空");
        }

        if (maintenanceReason == null || maintenanceReason.trim().isEmpty()) {
            throw new IllegalArgumentException("维护原因不能为空");
        }

        if (maintenanceBy == null || maintenanceBy <= 0) {
            throw new IllegalArgumentException("维护人员信息不合法");
        }

        // 锁定设备，避免与设备分配等操作同时修改状态
        Equipment equipment = equipmentMapper.findByIdForUpdate(equipmentId);

        if (equipment == null) {
            throw new IllegalArgumentException("设备不存在");
        }

        if (!"IDLE".equals(equipment.getStatus())) {
            throw new IllegalArgumentException(
                    "只有闲置设备才能发起维护，当前设备状态：" + equipment.getStatus()
            );
        }

        // 检查是否仍有关联的未完成工序任务
        int unfinishedCount =
                equipmentMapper.countUnfinishedTasksByEquipmentId(equipmentId);

        if (unfinishedCount > 0) {
            throw new IllegalArgumentException(
                    "设备存在未完成工序任务，不能发起维护"
            );
        }

        // 防止出现重复的维护中记录
        EquipmentMaintenance current =
                maintenanceMapper.findInProgressByEquipmentId(equipmentId);

        if (current != null) {
            throw new IllegalArgumentException("设备已有正在进行的维护记录");
        }

        EquipmentMaintenance maintenance = new EquipmentMaintenance();
        maintenance.setEquipmentId(equipmentId);
        maintenance.setMaintenanceType(maintenanceType.trim());
        maintenance.setMaintenanceReason(maintenanceReason.trim());
        maintenance.setMaintenanceContent(maintenanceContent);
        maintenance.setMaintenanceBy(maintenanceBy);

        int insertRows = maintenanceMapper.insert(maintenance);

        if (insertRows != 1) {
            throw new IllegalArgumentException("创建维护记录失败");
        }

        // 条件更新，确保设备仍然是 IDLE
        int updateRows =
                equipmentMapper.updateStatusIfCurrent(
                        equipmentId,
                        "IDLE",
                        "MAINTENANCE"
                );

        if (updateRows != 1) {
            throw new IllegalArgumentException(
                    "设备状态已发生变化，发起维护失败"
            );
        }
    }

    /**
     * 完成设备维护
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeMaintenance(
            Long equipmentId,
            String maintenanceResult) {

        if (maintenanceResult == null || maintenanceResult.trim().isEmpty()) {
            throw new IllegalArgumentException("维护结果不能为空");
        }

        Equipment equipment = equipmentMapper.findByIdForUpdate(equipmentId);

        if (equipment == null) {
            throw new IllegalArgumentException("设备不存在");
        }

        if (!"MAINTENANCE".equals(equipment.getStatus())) {
            throw new IllegalArgumentException("设备当前不处于维护状态");
        }

        EquipmentMaintenance maintenance =
                maintenanceMapper.findInProgressByEquipmentId(equipmentId);

        if (maintenance == null) {
            throw new IllegalArgumentException("没有找到正在进行的维护记录");
        }

        int recordRows = maintenanceMapper.complete(
                maintenance.getId(),
                maintenanceResult.trim()
        );

        if (recordRows != 1) {
            throw new IllegalArgumentException("更新维护记录失败");
        }

        // 完成维护，同时更新设备状态和最近维护时间
        int equipmentRows =
                equipmentMapper.completeMaintenanceStatus(equipmentId);

        if (equipmentRows != 1) {
            throw new IllegalArgumentException("设备状态更新失败");
        }
    }

    /**
     * 查询设备维护历史
     */
    @Override
    public List<EquipmentMaintenance> findMaintenanceRecords(Long equipmentId) {

        findById(equipmentId);

        return maintenanceMapper.findByEquipmentId(equipmentId);
    }

    /**
     * 停用设备
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disable(Long equipmentId) {

        Equipment equipment = equipmentMapper.findByIdForUpdate(equipmentId);

        if (equipment == null) {
            throw new IllegalArgumentException("设备不存在");
        }

        if (!"IDLE".equals(equipment.getStatus())) {
            throw new IllegalArgumentException(
                    "只有闲置设备才能停用，当前设备状态：" + equipment.getStatus()
            );
        }

        int unfinishedCount =
                equipmentMapper.countUnfinishedTasksByEquipmentId(equipmentId);

        if (unfinishedCount > 0) {
            throw new IllegalArgumentException(
                    "设备存在未完成工序任务，不能停用"
            );
        }

        EquipmentMaintenance current =
                maintenanceMapper.findInProgressByEquipmentId(equipmentId);

        if (current != null) {
            throw new IllegalArgumentException("设备正在维护，不能停用");
        }

        int rows = equipmentMapper.updateStatusIfCurrent(
                equipmentId,
                "IDLE",
                "DISABLED"
        );

        if (rows != 1) {
            throw new IllegalArgumentException("设备停用失败，请刷新后重试");
        }
    }

    /**
     * 恢复设备
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restore(Long equipmentId) {

        Equipment equipment = equipmentMapper.findByIdForUpdate(equipmentId);

        if (equipment == null) {
            throw new IllegalArgumentException("设备不存在");
        }

        if (!"DISABLED".equals(equipment.getStatus())) {
            throw new IllegalArgumentException("只有已停用设备才能恢复");
        }

        int rows = equipmentMapper.updateStatusIfCurrent(
                equipmentId,
                "DISABLED",
                "IDLE"
        );

        if (rows != 1) {
            throw new IllegalArgumentException("设备恢复失败，请刷新后重试");
        }
    }
}
