package com.chipflow.chipflowserver.iot.controller;

import com.chipflow.chipflowserver.common.ApiResponse;
import com.chipflow.chipflowserver.iot.service.IotMonitorService;
import com.chipflow.chipflowserver.iot.vo.IotEquipmentMonitorVO;
import com.chipflow.chipflowserver.iot.vo.IotMonitorOverviewVO;
import com.chipflow.chipflowserver.iot.vo.IotTelemetryPointVO;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/iot")
@RequiredArgsConstructor
public class IotMonitorController {

    private final IotMonitorService iotMonitorService;

    /**
     * 查询物联网监控总览
     */
    @GetMapping("/overview")
    public ApiResponse<IotMonitorOverviewVO> overview() {

        return ApiResponse.success(
                iotMonitorService.getOverview()
        );
    }

    /**
     * 查询所有已接入 IoTDA 的设备
     */
    @GetMapping("/equipments")
    public ApiResponse<List<IotEquipmentMonitorVO>> equipments() {

        return ApiResponse.success(
                iotMonitorService.getEquipments()
        );
    }

    /**
     * 查询指定设备最新遥测数据
     */
    @GetMapping("/equipments/{equipmentId}/latest")
    public ApiResponse<IotEquipmentMonitorVO> latest(
            @PathVariable Long equipmentId
    ) {

        return ApiResponse.success(
                iotMonitorService.getLatest(equipmentId)
        );
    }

    /**
     * 查询指定设备历史遥测数据
     */
    @GetMapping("/equipments/{equipmentId}/history")
    public ApiResponse<List<IotTelemetryPointVO>> history(
            @PathVariable Long equipmentId,
            @RequestParam(required = false) Integer limit
    ) {

        return ApiResponse.success(
                iotMonitorService.getHistory(
                        equipmentId,
                        limit
                )
        );
    }

    /**
     * 查询当前处于故障状态的设备
     */
    @GetMapping("/alarms")
    public ApiResponse<List<IotEquipmentMonitorVO>> alarms(
            @RequestParam(required = false) Integer limit
    ) {

        return ApiResponse.success(
                iotMonitorService.getCurrentAlarms(limit)
        );
    }
}