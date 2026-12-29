package com.chipflow.chipflowserver.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "chipflow.iotda")
public class HuaweiIotdaProperties {

    private boolean enabled;

    private String ak;

    private String sk;

    private String projectId;

    private String regionId;

    private String endpoint;

    private String productId;

    private String appId;

    private boolean derivedAuth;
}