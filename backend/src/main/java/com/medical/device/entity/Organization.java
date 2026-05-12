package com.medical.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_organization")
public class Organization {

    @TableId(type = IdType.AUTO)
    private Long orgId;
    private String orgName;
    private String orgType;
    private String contactName;
    private String contactPhone;
    private String address;
    private String licenseNo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
