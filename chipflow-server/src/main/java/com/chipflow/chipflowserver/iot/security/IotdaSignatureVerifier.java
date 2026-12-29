package com.chipflow.chipflowserver.iot.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

@Component
public class IotdaSignatureVerifier {

    private final String token;

    public IotdaSignatureVerifier(
            @Value("${chipflow.iotda.webhook-token}") String token
    ) {
        this.token = token;
    }

    public boolean verify(
            String timestamp,
            String nonce,
            String signature
    ) {

        if (token == null || token.isBlank()
                || timestamp == null || timestamp.isBlank()
                || nonce == null || nonce.isBlank()
                || signature == null || signature.isBlank()) {
            return false;
        }

        try {
            long timestampMillis = Long.parseLong(timestamp);

            long now = Instant.now().toEpochMilli();
            long tolerance = Duration.ofMinutes(5).toMillis();

            if (timestampMillis < now - tolerance
                    || timestampMillis > now + tolerance) {
                return false;
            }

            List<String> values = new ArrayList<>();
            values.add(token);
            values.add(timestamp);
            values.add(nonce);

            values.sort(String::compareTo);

            String raw = String.join("", values);

            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            String expected = HexFormat.of().formatHex(
                    digest.digest(raw.getBytes(StandardCharsets.UTF_8))
            );

            String actual = signature.toLowerCase(Locale.ROOT);

            return MessageDigest.isEqual(
                    expected.getBytes(StandardCharsets.US_ASCII),
                    actual.getBytes(StandardCharsets.US_ASCII)
            );

        } catch (Exception e) {
            return false;
        }
    }
}