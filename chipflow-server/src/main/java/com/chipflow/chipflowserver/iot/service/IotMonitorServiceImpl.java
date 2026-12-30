package com.chipflow.chipflowserver.iot.service;

import com.chipflow.chipflowserver.iot.mapper.IotMonitorMapper;
import com.chipflow.chipflowserver.iot.vo.IotEquipmentMonitorVO;
import com.chipflow.chipflowserver.iot.vo.IotMonitorOverviewVO;
import com.chipflow.chipflowserver.iot.vo.IotTelemetryPointVO;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class IotMonitorServiceImpl implements IotMonitorService {

    private static final int DEFAULT_HISTORY_LIMIT = 100;

    private static final int MAX_HISTORY_LIMIT = 500;

    private static final int DEFAULT_ALARM_LIMIT = 20;

    private static final int MAX_ALARM_LIMIT = 100;

    private final IotMonitorMapper iotMonitorMapper;

    @Override
    public IotMonitorOverviewVO getOverview() {
        return iotMonitorMapper.findOverview();
    }

    @Override
    public List<IotEquipmentMonitorVO> getEquipments() {
        return iotMonitorMapper.findEquipments();
    }

    @Override
    public IotEquipmentMonitorVO getLatest(Long equipmentId) {

        validateEquipmentId(equipmentId);

        return iotMonitorMapper.findLatestByEquipmentId(equipmentId);
    }

    @Override
    public List<IotTelemetryPointVO> getHistory(
            Long equipmentId,
            Integer limit
    ) {

        validateEquipmentId(equipmentId);

        int safeLimit = limit == null
                ? DEFAULT_HISTORY_LIMIT
                : limit;

        if (safeLimit < 1 || safeLimit > MAX_HISTORY_LIMIT) {
            throw new IllegalArgumentException(
                    "历史数据查询数量必须在1到500之间"
            );
        }

        return iotMonitorMapper.findHistory(
                equipmentId,
                safeLimit
        );
    }

    @Override
    public List<IotEquipmentMonitorVO> getCurrentAlarms(Integer limit) {

        int safeLimit = limit == null
                ? DEFAULT_ALARM_LIMIT
                : limit;

        if (safeLimit < 1 || safeLimit > MAX_ALARM_LIMIT) {
            throw new IllegalArgumentException(
                    "告警查询数量必须在1到100之间"
            );
        }

        return iotMonitorMapper.findCurrentAlarms(safeLimit);
    }

    private void validateEquipmentId(Long equipmentId) {

        if (equipmentId == null || equipmentId <= 0) {
            throw new IllegalArgumentException("设备ID不合法");
        }
    }
}