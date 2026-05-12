package com.medical.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_flow_record")
public class FlowRecord {

    @TableId(type = IdType.AUTO)
    private Long flowId;
    private Long deviceId;
    private String deviceCode;
    private String eventType;
    private Long fromOrgId;
    private String fromOrgName;
    private Long toOrgId;
    private String toOrgName;
    private String operator;
    private LocalDateTime operateTime;
    private Long businessId;
    private String businessType;
    private String remark;
    private String dataHash;
    private String txHash;
    private Long blockNumber;
    private String chainStatus;
    private String verifyStatus;
}
