package com.medical.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_purchase_order")
public class PurchaseOrder {

    @TableId(type = IdType.AUTO)
    private Long orderId;
    private Long deviceId;
    private String deviceCode;
    private Long supplierId;
    private String supplierName;
    private Long hospitalId;
    private String hospitalName;
    private LocalDateTime applyTime;
    private LocalDateTime approveTime;
    private LocalDateTime receiveTime;
    private String status;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
