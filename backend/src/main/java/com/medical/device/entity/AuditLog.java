package com.medical.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_audit_log")
public class AuditLog {

    @TableId(type = IdType.AUTO)
    private Long auditId;

    private Long userId;
    private String username;
    private String role;
    private Long orgId;
    private String orgName;

    private String action;
    private String resourceType;
    private String resourceId;

    private String ipAddress;
    private String userAgent;
    private Integer success;
    private String message;
    private LocalDateTime createdAt;
}
