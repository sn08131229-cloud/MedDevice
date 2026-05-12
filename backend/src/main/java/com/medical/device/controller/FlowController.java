package com.medical.device.controller;

import com.medical.device.common.Result;
import com.medical.device.entity.FlowRecord;
import com.medical.device.service.FlowRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class FlowController {

    private final FlowRecordService flowRecordService;

    @GetMapping("/flows")
    public Result<List<FlowRecord>> list(@RequestParam(required = false) String deviceCode,
                                         @RequestParam(required = false) Long orgId,
                                         @RequestParam(required = false) String eventType,
                                         @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
                                         @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        return Result.success(flowRecordService.list(deviceCode, null, orgId, eventType, startTime, endTime));
    }

    @GetMapping("/flows/byTxHash/{txHash}")
    public Result<FlowRecord> byTxHash(@PathVariable String txHash) {
        return Result.success(flowRecordService.getByTxHash(txHash));
    }

    @GetMapping("/flows/verify/{flowId}")
    public Result<Map<String, Object>> verify(@PathVariable Long flowId) {
        boolean matched = flowRecordService.verify(flowId);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("flowId", flowId);
        data.put("matched", matched);
        data.put("verifyStatus", matched ? "PASS" : "FAILED");
        return Result.success(data);
    }
}
