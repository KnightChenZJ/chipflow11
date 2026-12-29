package com.chipflow.chipflowserver.iot.service;

import com.chipflow.chipflowserver.iot.IotdaIntegrationException;
import com.chipflow.chipflowserver.config.HuaweiIotdaProperties;
import com.huaweicloud.sdk.core.exception.ConnectionException;
import com.huaweicloud.sdk.core.exception.RequestTimeoutException;
import com.huaweicloud.sdk.core.exception.ServiceResponseException;
import com.huaweicloud.sdk.iotda.v5.IoTDAClient;
import com.huaweicloud.sdk.iotda.v5.model.AddDevice;
import com.huaweicloud.sdk.iotda.v5.model.AddDeviceRequest;
import com.huaweicloud.sdk.iotda.v5.model.AddDeviceResponse;
import com.huaweicloud.sdk.iotda.v5.model.AuthInfo;
import com.huaweicloud.sdk.iotda.v5.model.DeleteDeviceRequest;


import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
@Slf4j
@ConditionalOnProperty(
        prefix = "chipflow.iotda",
        name = "enabled",
        havingValue = "true"
)
public class HuaweiIotdaDeviceService {

    private static final String SECRET_CHARS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
                    + "abcdefghijklmnopqrstuvwxyz"
                    + "0123456789_-";

    private static final SecureRandom RANDOM = new SecureRandom();

    private final IoTDAClient client;

    private final HuaweiIotdaProperties properties;

    public HuaweiIotdaDeviceService(
            IoTDAClient client,
            HuaweiIotdaProperties properties
    ) {
        this.client = client;
        this.properties = properties;
    }

    /**
     * 在华为云 IoTDA 注册设备
     */
    public IotdaDeviceRegistration registerDevice(
            String nodeId,
            String equipmentName
    ) {

        validateNodeId(nodeId);

        String productId = properties.getProductId();

        if (productId == null || productId.isBlank()) {
            throw new IotdaIntegrationException(
                    "未配置华为云 IoTDA Product ID"
            );
        }

        String deviceSecret = generateDeviceSecret();

        String deviceName = normalizeDeviceName(
                equipmentName,
                nodeId
        );

        AuthInfo authInfo = new AuthInfo()
                .withAuthType("SECRET")
                .withSecret(deviceSecret)
                .withSecureAccess(true)
                .withTimeout(0);

        AddDevice body = new AddDevice()
                .withNodeId(nodeId)
                .withDeviceName(deviceName)
                .withProductId(productId)
                .withAuthInfo(authInfo)
                .withDescription("由 ChipFlow 自动注册");

        // 默认资源空间不需要填写 app_id。
        // 如果以后切换到其他资源空间，再通过配置传入真实资源空间 ID。
        if (properties.getAppId() != null
                && !properties.getAppId().isBlank()) {
            body.withAppId(properties.getAppId());
        }

        AddDeviceRequest request = new AddDeviceRequest()
                .withBody(body);

        try {

            AddDeviceResponse response = client.addDevice(request);

            String deviceId = response.getDeviceId();

            if (deviceId == null || deviceId.isBlank()) {
                // 根据华为云规则生成的设备 ID 作为兜底。
                deviceId = productId + "_" + nodeId;
            }

            log.info(
                    "IoTDA设备注册成功，nodeId={}, deviceId={}",
                    nodeId,
                    deviceId
            );

            return new IotdaDeviceRegistration(
                    productId,
                    deviceId,
                    nodeId,
                    deviceSecret
            );

        } catch (ServiceResponseException e) {

            log.warn(
                    "IoTDA注册失败，HTTP状态码={}, errorCode={}, requestId={}",
                    e.getHttpStatusCode(),
                    e.getErrorCode(),
                    e.getRequestId()
            );

            throw new IotdaIntegrationException(
                    "华为云设备注册失败，HTTP状态码："
                            + e.getHttpStatusCode()
                            + "，错误码："
                            + e.getErrorCode()
                            + "。请检查 Product ID、区域和 IAM 权限。"
            );

        } catch (ConnectionException | RequestTimeoutException e) {

            log.error("连接华为云 IoTDA 失败", e);

            throw new IotdaIntegrationException(
                    "无法连接华为云 IoTDA，请检查应用侧 Endpoint 和网络连接"
            );
        }
    }

    /**
     * 删除云端设备，用于本地数据库保存失败时的补偿操作。
     */
    public void deleteDevice(String deviceId) {

        DeleteDeviceRequest request = new DeleteDeviceRequest()
                .withDeviceId(deviceId);

        try {

            client.deleteDevice(request);

            log.warn(
                    "已清理未完成绑定的 IoTDA 设备，deviceId={}",
                    deviceId
            );

        } catch (Exception e) {

            log.error(
                    "IoTDA设备自动清理失败，deviceId={}",
                    deviceId,
                    e
            );

            throw new IotdaIntegrationException(
                    "云端设备自动清理失败，设备ID：" + deviceId
            );
        }
    }

    /**
     * 生成符合华为云要求的设备密钥。
     *
     * 32 位，仅包含字母、数字、下划线和连接符。
     */
    private String generateDeviceSecret() {

        StringBuilder builder = new StringBuilder(32);

        for (int i = 0; i < 32; i++) {

            int index = RANDOM.nextInt(
                    SECRET_CHARS.length()
            );

            builder.append(SECRET_CHARS.charAt(index));
        }

        return builder.toString();
    }

    private void validateNodeId(String nodeId) {

        if (nodeId == null
                || !nodeId.matches("[A-Za-z0-9_-]{4,64}")) {

            throw new IllegalArgumentException(
                    "启用 IoTDA 注册时，设备编号必须为4到64位字母、数字、下划线或连接符"
            );
        }
    }

    private String normalizeDeviceName(
            String equipmentName,
            String nodeId
    ) {

        if (equipmentName == null || equipmentName.isBlank()) {
            return nodeId;
        }

        String result = equipmentName.trim()
                .replaceAll(
                        "[^\\p{IsHan}A-Za-z0-9_?'#().,&%@!\\-]",
                        "-"
                );

        return result.isBlank() ? nodeId : result;
    }
}