package com.medical.device.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.medical.device.common.TraceConstants;
import com.medical.device.config.ChainProperties;
import com.medical.device.entity.Device;
import com.medical.device.entity.FlowRecord;
import com.medical.device.mapper.BorrowOrderMapper;
import com.medical.device.mapper.DeviceMapper;
import com.medical.device.mapper.FlowRecordMapper;
import com.medical.device.mapper.PurchaseOrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final DeviceMapper deviceMapper;
    private final FlowRecordMapper flowRecordMapper;
    private final PurchaseOrderMapper purchaseOrderMapper;
    private final BorrowOrderMapper borrowOrderMapper;
    private final ChainProperties chainProperties;

    public Map<String, Object> stats() {
        LocalDate today = LocalDate.now();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("deviceTotal", deviceMapper.selectCount(new LambdaQueryWrapper<>()));
        data.put("inStockCount", deviceMapper.selectCount(new LambdaQueryWrapper<Device>()
                .in(Device::getStatus, TraceConstants.DeviceStatus.IN_STOCK, TraceConstants.DeviceStatus.RETURNED)));
        data.put("borrowedCount", deviceMapper.selectCount(new LambdaQueryWrapper<Device>()
                .eq(Device::getStatus, TraceConstants.DeviceStatus.BORROWED)));
        data.put("todayFlowCount", flowRecordMapper.selectCount(new LambdaQueryWrapper<FlowRecord>()
                .ge(FlowRecord::getOperateTime, today.atStartOfDay())
                .lt(FlowRecord::getOperateTime, today.plusDays(1).atStartOfDay())));
        data.put("purchaseOrderCount", purchaseOrderMapper.selectCount(new LambdaQueryWrapper<>()));
        data.put("borrowOrderCount", borrowOrderMapper.selectCount(new LambdaQueryWrapper<>()));
        data.put("chainMode", chainProperties.isMock() ? "MOCK" : "REAL");
        data.put("serverTime", LocalDateTime.now().withNano(0).toString());
        data.put("recentFlows", flowRecordMapper.selectList(new LambdaQueryWrapper<FlowRecord>()
                .orderByDesc(FlowRecord::getOperateTime)
                .last("limit 8")));
        return data;
    }
}
