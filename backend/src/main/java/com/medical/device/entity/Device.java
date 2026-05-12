package com.medical.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_device")
public class Device {

    @TableId(type = IdType.AUTO)
    private Long deviceId;
    private String deviceCode;
    private String deviceName;
    private String deviceType;
    private String model;
    private String manufacturer;
    private Long supplierId;
    private String supplierName;
    private String batchNo;
    private String serialNo;
    private LocalDate productionDate;
    private LocalDate validUntil;
    private Long currentOwnerOrgId;
    private String currentOwnerOrgName;
    private Long currentHolderOrgId;
    private String currentHolderOrgName;
    private String status;
    private String maintenanceStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
