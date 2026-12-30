package com.chipflow.chipflowserver.config;

import com.huaweicloud.sdk.core.auth.BasicCredentials;
import com.huaweicloud.sdk.core.region.Region;
import com.huaweicloud.sdk.iotda.v5.IoTDAClient;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HuaweiIotdaConfig {

    @Bean
    @ConditionalOnProperty(
            prefix = "chipflow.iotda",
            name = "enabled",
            havingValue = "true"
    )
    public IoTDAClient ioTDAClient(
            HuaweiIotdaProperties properties
    ) {

        require(properties.getAk(), "AK");
        require(properties.getSk(), "SK");
        require(properties.getProjectId(), "Project ID");
        require(properties.getRegionId(), "Region ID");
        require(properties.getEndpoint(), "Endpoint");

        BasicCredentials credentials = new BasicCredentials()
                .withAk(properties.getAk())
                .withSk(properties.getSk())
                .withProjectId(properties.getProjectId());

        if (properties.isDerivedAuth()) {
            credentials.withDerivedPredicate(
                    BasicCredentials.DEFAULT_DERIVED_PREDICATE
            );
        }

        return IoTDAClient.newBuilder()
                .withCredential(credentials)
                .withRegion(
                        new Region(
                                properties.getRegionId(),
                                properties.getEndpoint()
                        )
                )
                .build();
    }

    private void require(String value, String name) {

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "华为云 IoTDA 配置缺失：" + name
            );
        }
    }
}