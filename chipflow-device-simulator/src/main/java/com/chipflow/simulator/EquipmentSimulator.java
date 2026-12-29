package com.chipflow.simulator;

import com.huaweicloud.sdk.iot.device.IoTDevice;
import com.huaweicloud.sdk.iot.device.client.requests.ServiceProperty;
import com.huaweicloud.sdk.iot.device.transport.ActionListener;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class EquipmentSimulator {

    private static final String SERVICE_ID = "EquipmentTelemetry";

    public static void main(String[] args) throws Exception {

        String serverUri = requiredEnv("IOTDA_SERVER_URI");
        String deviceId = requiredEnv("IOTDA_DEVICE_ID");
        String deviceSecret = requiredEnv("IOTDA_DEVICE_SECRET");

        File caFile = loadCaFile();

        IoTDevice device = new IoTDevice(
                serverUri,
                deviceId,
                deviceSecret,
                caFile
        );

        if (device.init() != 0) {
            throw new IllegalStateException("IoTDA设备连接失败");
        }

        System.out.println("ChipFlow模拟设备已连接IoTDA");
        System.out.println("设备编号：CF-LITHO-001");
        System.out.println("Device ID：" + deviceId);

        double temperature = 55.0;
        double vibration = 0.8;
        long count = 0;

        while (!Thread.currentThread().isInterrupted()) {

            ThreadLocalRandom random =
                    ThreadLocalRandom.current();

            count++;

            temperature = clamp(
                    temperature + random.nextDouble(-0.8, 0.8),
                    40.0,
                    80.0
            );

            boolean fault = count % 12 == 0;

            vibration = fault
                    ? random.nextDouble(2.0, 2.5)
                    : clamp(
                    vibration + random.nextDouble(-0.08, 0.08),
                    0.1,
                    1.8
            );

            int rpm = fault
                    ? 0
                    : random.nextInt(1400, 1601);

            String runningState =
                    fault ? "FAULT" : "RUNNING";

            int alarmCode =
                    fault ? 101 : 0;

            Map<String, Object> properties =
                    new HashMap<>();

            properties.put("temperature", round(temperature));
            properties.put("vibration", round(vibration));
            properties.put("rpm", rpm);
            properties.put("runningState", runningState);
            properties.put("alarmCode", alarmCode);

            reportProperties(device, properties);

            System.out.println(
                    "temperature=" + round(temperature)
                            + ", vibration=" + round(vibration)
                            + ", rpm=" + rpm
                            + ", runningState=" + runningState
                            + ", alarmCode=" + alarmCode
            );

            Thread.sleep(5000);
        }
    }

    private static void reportProperties(
            IoTDevice device,
            Map<String, Object> properties
    ) {

        ServiceProperty serviceProperty =
                new ServiceProperty();

        serviceProperty.setServiceId(SERVICE_ID);
        serviceProperty.setProperties(properties);

        device.getClient().reportProperties(
                List.of(serviceProperty),
                new ActionListener() {

                    @Override
                    public void onSuccess(Object context) {
                        System.out.println("设备属性上报成功");
                    }

                    @Override
                    public void onFailure(
                            Object context,
                            Throwable error
                    ) {
                        System.err.println(
                                "设备属性上报失败：" + error.getMessage()
                        );
                    }
                }
        );
    }

    private static File loadCaFile() throws Exception {

        InputStream resource =
                EquipmentSimulator.class
                        .getClassLoader()
                        .getResourceAsStream("ca.jks");

        if (resource == null) {
            throw new IllegalStateException(
                    "未找到ca.jks，请检查resources目录"
            );
        }

        Path path = Files.createTempFile(
                "chipflow-iotda-ca-",
                ".jks"
        );

        try (resource) {
            Files.copy(
                    resource,
                    path,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }

        path.toFile().deleteOnExit();

        return path.toFile();
    }

    private static String requiredEnv(String name) {

        String value = System.getenv(name);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "缺少环境变量：" + name
            );
        }

        return value.trim();
    }

    private static double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    private static double clamp(
            double value,
            double min,
            double max
    ) {
        return Math.max(min, Math.min(max, value));
    }
}
