
package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.entity.Equipment;
import com.chipflow.chipflowserver.entity.EquipmentMaintenance;
import com.chipflow.chipflowserver.mapper.EquipmentMapper;
import com.chipflow.chipflowserver.mapper.EquipmentMaintenanceMapper;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import com.chipflow.chipflowserver.dto.EquipmentCreateRequest;
import com.chipflow.chipflowserver.iot.IotdaIntegrationException;
import com.chipflow.chipflowserver.iot.service.HuaweiIotdaDeviceService;
import com.chipflow.chipflowserver.iot.service.IotdaDeviceRegistration;
import com.chipflow.chipflowserver.vo.EquipmentCreateResultVO;
import org.springframework.beans.factory.ObjectProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Service
public class EquipmentServiceImpl implements EquipmentService {

    private final EquipmentMapper equipmentMapper;
    private final EquipmentMaintenanceMapper maintenanceMapper;

    private static final Logger log =
            LoggerFactory.getLogger(EquipmentServiceImpl.class);

    private final EquipmentRegistrationPersistenceService registrationPersistenceService;

    private final ObjectProvider<HuaweiIotdaDeviceService> iotdaDeviceServiceProvider;

    public EquipmentServiceImpl(
            EquipmentMapper equipmentMapper,
            EquipmentMaintenanceMapper maintenanceMapper,
            EquipmentRegistrationPersistenceService registrationPersistenceService,
            ObjectProvider<HuaweiIotdaDeviceService> iotdaDeviceServiceProvider
    ) {

        this.equipmentMapper = equipmentMapper;
        this.maintenanceMapper = maintenanceMapper;
        this.registrationPersistenceService = registrationPersistenceService;
        this.iotdaDeviceServiceProvider = iotdaDeviceServiceProvider;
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

    @Override
    public EquipmentCreateResultVO create(
            EquipmentCreateRequest request
    ) {

        if (request == null) {
            throw new IllegalArgumentException("设备信息不能为空");
        }

        Equipment equipment = new Equipment();

        equipment.setEquipmentCode(
                request.getEquipmentCode() == null
                        ? null
                        : request.getEquipmentCode().trim()
        );

        equipment.setEquipmentName(
                request.getEquipmentName() == null
                        ? null
                        : request.getEquipmentName().trim()
        );

        equipment.setEquipmentType(request.getEquipmentType());
        equipment.setManufacturer(request.getManufacturer());
        equipment.setModel(request.getModel());
        equipment.setProductionLineId(request.getProductionLineId());

        String code = equipment.getEquipmentCode();

        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("设备编号不能为空");
        }

        if (equipment.getEquipmentName() == null
                || equipment.getEquipmentName().isBlank()) {
            throw new IllegalArgumentException("设备名称不能为空");
        }

        if (equipmentMapper.findByEquipmentCode(code) != null) {
            throw new IllegalArgumentException("设备编号已经存在");
        }

        equipment.setStatus("IDLE");

        boolean registerIotda =
                Boolean.TRUE.equals(request.getRegisterIotda());

        EquipmentCreateResultVO result =
                new EquipmentCreateResultVO();

        result.setEquipmentCode(code);
        result.setIotdaRegistered(false);

        // 只在 ChipFlow 本地创建设备
        if (!registerIotda) {

            int rows = equipmentMapper.insert(equipment);

            if (rows != 1 || equipment.getId() == null) {
                throw new IllegalStateException("设备新增失败");
            }

            result.setEquipmentId(equipment.getId());

            return result;
        }

        // 启用 IoTDA 注册时，Node ID 使用设备编号
        if (!code.matches("[A-Za-z0-9_-]{4,64}")) {
            throw new IllegalArgumentException(
                    "启用 IoTDA 注册时，设备编号必须为4到64位字母、数字、下划线或连接符"
            );
        }

        HuaweiIotdaDeviceService iotdaService =
                iotdaDeviceServiceProvider.getIfAvailable();

        if (iotdaService == null) {
            throw new IotdaIntegrationException(
                    "华为云 IoTDA 尚未启用，请检查 IOTDA_ENABLED 配置"
            );
        }

        // 第一步：在华为云注册设备
        IotdaDeviceRegistration registration =
                iotdaService.registerDevice(
                        code,
                        equipment.getEquipmentName()
                );

        try {

            // 第二步：在一个本地事务中创建设备档案和绑定记录
            Long equipmentId =
                    registrationPersistenceService.createAndBind(
                            equipment,
                            registration.productId(),
                            registration.deviceId(),
                            registration.nodeId()
                    );

            result.setEquipmentId(equipmentId);
            result.setIotdaRegistered(true);
            result.setProductId(registration.productId());
            result.setDeviceId(registration.deviceId());
            result.setNodeId(registration.nodeId());

            // 仅向本次创建操作的管理员返回一次
            result.setDeviceSecret(registration.deviceSecret());

            log.info(
                    "ChipFlow设备与IoTDA绑定成功，equipmentId={}, deviceId={}",
                    equipmentId,
                    registration.deviceId()
            );

            return result;

        } catch (RuntimeException e) {

            // 数据库事务失败后，尝试删除刚注册的云端设备
            try {

                iotdaService.deleteDevice(
                        registration.deviceId()
                );

            } catch (Exception cleanupException) {

                log.error(
                        "本地设备保存失败，且IoTDA自动清理失败，deviceId={}",
                        registration.deviceId(),
                        cleanupException
                );

                throw new IotdaIntegrationException(
                        "本地设备保存失败，且云端设备自动清理失败。"
                                + "请在 IoTDA 控制台核查设备："
                                + registration.deviceId()
                );
            }

            throw e;
        }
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
