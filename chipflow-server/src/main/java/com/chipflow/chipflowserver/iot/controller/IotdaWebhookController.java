package com.chipflow.chipflowserver.iot.controller;

import com.chipflow.chipflowserver.iot.security.IotdaSignatureVerifier;
import com.chipflow.chipflowserver.iot.service.IotdaTelemetryService;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/internal/iotda")
@RequiredArgsConstructor
@Slf4j
public class IotdaWebhookController {

    private final IotdaSignatureVerifier signatureVerifier;
    private final IotdaTelemetryService telemetryService;

    @PostMapping("/events")
    public ResponseEntity<Void> receive(
            @RequestHeader(value = "timestamp", required = false)
            String timestamp,

            @RequestHeader(value = "nonce", required = false)
            String nonce,

            @RequestHeader(value = "signature", required = false)
            String signature,

            @RequestBody JsonNode body
    ) throws Exception {

        boolean valid = signatureVerifier.verify(
                timestamp,
                nonce,
                signature
        );

        if (!valid) {
            log.warn("IoTDA推送签名校验失败");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        telemetryService.handle(body);

        return ResponseEntity.ok().build();
    }
}
