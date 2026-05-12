package com.medical.device.service;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class DataHashService {

    public static final DateTimeFormatter FLOW_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public String hashFlow(String deviceCode, String eventType, Long fromOrgId, Long toOrgId,
                           Long businessId, String businessType, String operator,
                           LocalDateTime operateTime, String remark) {
        String payload = join(deviceCode, eventType, value(fromOrgId), value(toOrgId),
                value(businessId), businessType, operator, FLOW_TIME_FORMATTER.format(operateTime), remark);
        return sha256(payload);
    }

    private String join(String... values) {
        return String.join("|", values);
    }

    private String value(Object value) {
        return value == null ? "" : value.toString();
    }

    public String sha256(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 计算失败", e);
        }
    }
}
