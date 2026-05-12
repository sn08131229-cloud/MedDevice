package com.medical.device.service;

import com.medical.device.entity.AuditLog;
import com.medical.device.entity.User;
import com.medical.device.mapper.AuditLogMapper;
import com.medical.device.security.ClientIpUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogMapper auditLogMapper;

    public void record(
            String action,
            String resourceType,
            String resourceId,
            User user,
            HttpServletRequest request,
            boolean success,
            String message
    ) {
        AuditLog auditLog = new AuditLog();

        if (user != null) {
            auditLog.setUserId(user.getId());
            auditLog.setUsername(user.getUsername());
            auditLog.setRole(user.getRole());
            auditLog.setOrgId(user.getOrgId());
            auditLog.setOrgName(user.getOrgName());
        }

        auditLog.setAction(limit(action, 64));
        auditLog.setResourceType(limit(resourceType, 64));
        auditLog.setResourceId(limit(resourceId, 128));
        auditLog.setIpAddress(limit(ClientIpUtils.getClientIp(request), 64));
        auditLog.setUserAgent(limit(ClientIpUtils.getUserAgent(request), 512));
        auditLog.setSuccess(success ? 1 : 0);
        auditLog.setMessage(limit(message, 512));
        auditLog.setCreatedAt(LocalDateTime.now());

        saveQuietly(auditLog);
    }

    public void recordAnonymous(
            String action,
            String username,
            HttpServletRequest request,
            boolean success,
            String message
    ) {
        AuditLog auditLog = new AuditLog();
        auditLog.setUsername(limit(username, 64));
        auditLog.setAction(limit(action, 64));
        auditLog.setResourceType("AUTH");
        auditLog.setResourceId(limit(username, 128));
        auditLog.setIpAddress(limit(ClientIpUtils.getClientIp(request), 64));
        auditLog.setUserAgent(limit(ClientIpUtils.getUserAgent(request), 512));
        auditLog.setSuccess(success ? 1 : 0);
        auditLog.setMessage(limit(message, 512));
        auditLog.setCreatedAt(LocalDateTime.now());

        saveQuietly(auditLog);
    }

    private void saveQuietly(AuditLog auditLog) {
        try {
            auditLogMapper.insert(auditLog);
        } catch (Exception e) {
            log.warn("Audit log write failed: {}", e.getMessage());
        }
    }

    private String limit(String value, int length) {
        if (value == null) {
            return "";
        }
        return value.length() > length ? value.substring(0, length) : value;
    }
}
