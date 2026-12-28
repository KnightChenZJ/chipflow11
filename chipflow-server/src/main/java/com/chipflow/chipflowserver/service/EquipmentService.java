
package com.chipflow.chipflowserver.service;

import com.chipflow.chipflowserver.entity.Equipment;

import java.util.List;

public interface EquipmentService {

    /**
     * 查询全部设备
     */
    List<Equipment> findAll();

    /**
     * 根据 ID 查询设备
     */
    Equipment findById(Long id);

    /**
     * 新增设备
     */
    void create(Equipment equipment);

    /**
     * 修改设备
     */
    void update(Long id, Equipment equipment);

    /**
     * 删除设备
     */
    void delete(Long id);
}
