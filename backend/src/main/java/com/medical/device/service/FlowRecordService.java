package com.medical.device.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.medical.device.common.BizException;
import com.medical.device.common.TraceConstants;
import com.medical.device.entity.Device;
import com.medical.device.entity.FlowRecord;
import com.medical.device.entity.Organization;
import com.medical.device.entity.User;
import com.medical.device.mapper.FlowRecordMapper;
import com.medical.device.service.chain.ChainResult;
import com.medical.device.service.chain.ChainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FlowRecordService {

    private final FlowRecordMapper flowRecordMapper;
    private final DataHashService dataHashService;
    private final ChainService chainService;

    public FlowRecord createFlow(Device device, String eventType,
                                 Organization fromOrg, Organization toOrg,
                                 User operator, Long businessId,
                                 String businessType, String remark) {
        LocalDateTime operateTime = LocalDateTime.now().withNano(0);
        Long fromOrgId = fromOrg == null ? null : fromOrg.getOrgId();
        Long toOrgId = toOrg == null ? null : toOrg.getOrgId();
        String safeRemark = remark == null ? "" : remark;
        String dataHash = dataHashService.hashFlow(device.getDeviceCode(), eventType, fromOrgId, toOrgId,
                businessId, businessType, operator.getUsername(), operateTime, safeRemark);

        ChainResult chainResult = TraceConstants.EventType.DEVICE_REGISTER.equals(eventType)
                ? chainService.registerDevice(device.getDeviceCode(), eventType, dataHash, operator.getUsername(), operateTime)
                : chainService.addFlowRecord(device.getDeviceCode(), eventType, dataHash, operator.getUsername(), operateTime);

        FlowRecord flow = new FlowRecord();
        flow.setDeviceId(device.getDeviceId());
        flow.setDeviceCode(device.getDeviceCode());
        flow.setEventType(eventType);
        flow.setFromOrgId(fromOrgId);
        flow.setFromOrgName(fromOrg == null ? "" : fromOrg.getOrgName());
        flow.setToOrgId(toOrgId);
        flow.setToOrgName(toOrg == null ? "" : toOrg.getOrgName());
        flow.setOperator(operator.getUsername());
        flow.setOperateTime(operateTime);
        flow.setBusinessId(businessId);
        flow.setBusinessType(businessType);
        flow.setRemark(safeRemark);
        flow.setDataHash(dataHash);
        flow.setTxHash(chainResult.getTxHash());
        flow.setBlockNumber(chainResult.getBlockNumber());
        flow.setChainStatus(chainResult.getChainStatus());
        flow.setVerifyStatus("PASS");
        flowRecordMapper.insert(flow);
        return flow;
    }

    public List<FlowRecord> list(String deviceCode, String txHash, Long orgId,
                                 String eventType, LocalDateTime startTime, LocalDateTime endTime) {
        LambdaQueryWrapper<FlowRecord> wrapper = new LambdaQueryWrapper<>();
        if (deviceCode != null && !deviceCode.isBlank()) {
            wrapper.eq(FlowRecord::getDeviceCode, deviceCode);
        }
        if (txHash != null && !txHash.isBlank()) {
            wrapper.eq(FlowRecord::getTxHash, txHash);
        }
        if (orgId != null) {
            wrapper.and(w -> w.eq(FlowRecord::getFromOrgId, orgId).or().eq(FlowRecord::getToOrgId, orgId));
        }
        if (eventType != null && !eventType.isBlank()) {
            wrapper.eq(FlowRecord::getEventType, eventType);
        }
        if (startTime != null) {
            wrapper.ge(FlowRecord::getOperateTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(FlowRecord::getOperateTime, endTime);
        }
        wrapper.orderByAsc(FlowRecord::getOperateTime).orderByAsc(FlowRecord::getFlowId);
        return flowRecordMapper.selectList(wrapper);
    }

    public FlowRecord getByTxHash(String txHash) {
        FlowRecord flow = flowRecordMapper.selectOne(new LambdaQueryWrapper<FlowRecord>().eq(FlowRecord::getTxHash, txHash));
        if (flow == null) {
            throw new BizException(404, "未找到该交易哈希对应的流转记录");
        }
        return flow;
    }

    public boolean verify(Long flowId) {
        FlowRecord flow = flowRecordMapper.selectById(flowId);
        if (flow == null) {
            throw new BizException(404, "流转记录不存在");
        }
        String recomputed = dataHashService.hashFlow(flow.getDeviceCode(), flow.getEventType(), flow.getFromOrgId(),
                flow.getToOrgId(), flow.getBusinessId(), flow.getBusinessType(), flow.getOperator(),
                flow.getOperateTime(), flow.getRemark());
        boolean matched = recomputed.equalsIgnoreCase(flow.getDataHash());
        flow.setVerifyStatus(matched ? "PASS" : "FAILED");
        flowRecordMapper.updateById(flow);
        return matched;
    }
}
