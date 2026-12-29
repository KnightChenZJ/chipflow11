package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.entity.Equipment;
import com.chipflow.chipflowserver.iot.mapper.EquipmentIotBindingMapper;
import com.chipflow.chipflowserver.mapper.EquipmentMapper;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EquipmentRegistrationPersistenceService {

    private final EquipmentMapper equipmentMapper;

    private final EquipmentIotBindingMapper bindingMapper;

    @Transactional(rollbackFor = Exception.class)
    public Long createAndBind(
            Equipment equipment,
            String productId,
            String deviceId,
            String nodeId
    ) {

        equipment.setStatus("IDLE");

        int equipmentRows = equipmentMapper.insert(equipment);

        if (equipmentRows != 1 || equipment.getId() == null) {
            throw new IllegalStateException("ChipFlow设备档案创建失败");
        }

        int bindingRows = bindingMapper.insertBinding(
                equipment.getId(),
                productId,
                deviceId,
                nodeId
        );

        if (bindingRows != 1) {
            throw new IllegalStateException("IoTDA设备绑定记录创建失败");
        }

        return equipment.getId();
    }
}