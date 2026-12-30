package com.chipflow.chipflowserver.iot;

public class IotdaIntegrationException extends RuntimeException {

    public IotdaIntegrationException(String message) {
        super(message);
    }

    public IotdaIntegrationException(
            String message,
            Throwable cause
    ) {
        super(message, cause);
    }
}