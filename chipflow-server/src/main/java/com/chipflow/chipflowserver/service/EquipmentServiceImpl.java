
    package com.chipflow.chipflowserver.service;

    import com.chipflow.chipflowserver.entity.Equipment;
    import com.chipflow.chipflowserver.mapper.EquipmentMapper;

    import org.springframework.stereotype.Service;
    import org.springframework.transaction.annotation.Transactional;

    import java.util.List;

    @Service
    public class EquipmentServiceImpl implements EquipmentService {

        private final EquipmentMapper equipmentMapper;

        public EquipmentServiceImpl(EquipmentMapper equipmentMapper) {
            this.equipmentMapper = equipmentMapper;
        }

        /**
         * 查询全部设备
         */
        @Override
        public List<Equipment> findAll() {
            return equipmentMapper.findAll();
        }

        /**
         * 根据 ID 查询设备
         */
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
         * 新增设备
         */
        @Override
        @Transactional
        public void create(Equipment equipment) {

            if (equipment == null) {
                throw new IllegalArgumentException("设备信息不能为空");
            }

            String equipmentCode = equipment.getEquipmentCode();
            String equipmentName = equipment.getEquipmentName();

            if (equipmentCode == null || equipmentCode.trim().isEmpty()) {
                throw new IllegalArgumentException("设备编号不能为空");
            }

            if (equipmentName == null || equipmentName.trim().isEmpty()) {
                throw new IllegalArgumentException("设备名称不能为空");
            }

            equipmentCode = equipmentCode.trim();

            // 检查设备编号是否重复
            Equipment existing =
                    equipmentMapper.findByEquipmentCode(equipmentCode);

            if (existing != null) {
                throw new IllegalArgumentException("设备编号已经存在");
            }

            equipment.setEquipmentCode(equipmentCode);
            equipment.setEquipmentName(equipmentName.trim());

            if (equipment.getStatus() == null
                    || equipment.getStatus().trim().isEmpty()) {
                equipment.setStatus("IDLE");
            } else {
                equipment.setStatus(equipment.getStatus().trim());
            }

            equipmentMapper.insert(equipment);
        }

        /**
         * 修改设备
         */
        @Override
        @Transactional
        public void update(Long id, Equipment equipment) {

            Equipment existing = findById(id);

            if (equipment == null) {
                throw new IllegalArgumentException("设备信息不能为空");
            }

            if (equipment.getEquipmentName() == null
                    || equipment.getEquipmentName().trim().isEmpty()) {
                throw new IllegalArgumentException("设备名称不能为空");
            }

            // 设备编号不允许通过普通编辑修改
            existing.setEquipmentName(equipment.getEquipmentName().trim());
            existing.setEquipmentType(equipment.getEquipmentType());
            existing.setManufacturer(equipment.getManufacturer());
            existing.setModel(equipment.getModel());
            existing.setProductionLineId(equipment.getProductionLineId());

// 已分配设备的状态由工序任务业务管理，不允许手动修改
            if ("RESERVED".equals(existing.getStatus())) {
                if (equipment.getStatus() != null
                        && !equipment.getStatus().trim().isEmpty()
                        && !existing.getStatus().equals(equipment.getStatus().trim())) {
                    throw new IllegalArgumentException(
                            "设备已分配给工序任务，不能手动修改设备状态"
                    );
                }
            } else if (equipment.getStatus() != null
                    && !equipment.getStatus().trim().isEmpty()) {
                existing.setStatus(equipment.getStatus().trim());
            }

            existing.setLastMaintenanceAt(equipment.getLastMaintenanceAt());

            equipmentMapper.update(existing);
        }

        /**
         * 删除设备
         */
        @Override
        @Transactional
        public void delete(Long id) {

            // 确认设备存在
            findById(id);

            // 检查设备是否已经被工序任务使用
            int taskCount = equipmentMapper.countByEquipmentId(id);

            if (taskCount > 0) {
                throw new IllegalArgumentException(
                        "该设备已经关联工序任务，不能删除"
                );
            }

            int rows = equipmentMapper.deleteById(id);

            if (rows == 0) {
                throw new IllegalArgumentException("设备删除失败");
            }
        }
    }
