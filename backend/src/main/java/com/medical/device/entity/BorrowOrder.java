package com.medical.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_borrow_order")
public class BorrowOrder {

    @TableId(type = IdType.AUTO)
    private Long borrowId;
    private Long deviceId;
    private String deviceCode;
    private Long lenderHospitalId;
    private String lenderHospitalName;
    private Long borrowerHospitalId;
    private String borrowerHospitalName;
    private String reason;
    private LocalDate expectedReturnDate;
    private LocalDateTime applyTime;
    private LocalDateTime approveTime;
    private LocalDateTime lendTime;
    private LocalDateTime receiveTime;
    private LocalDateTime returnApplyTime;
    private LocalDateTime returnConfirmTime;
    private String status;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
