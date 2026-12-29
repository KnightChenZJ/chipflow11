package com.chipflow.chipflowserver.iot.service;

import com.chipflow.chipflowserver.iot.vo.IotEquipmentMonitorVO;
import com.chipflow.chipflowserver.iot.vo.IotMonitorOverviewVO;
import com.chipflow.chipflowserver.iot.vo.IotTelemetryPointVO;

import java.util.List;

public interface IotMonitorService {

    IotMonitorOverviewVO getOverview();

    List<IotEquipmentMonitorVO> getEquipments();

    IotEquipmentMonitorVO getLatest(Long equipmentId);

    List<IotTelemetryPointVO> getHistory(
            Long equipmentId,
            Integer limit
    );

    List<IotEquipmentMonitorVO> getCurrentAlarms(Integer limit);
}