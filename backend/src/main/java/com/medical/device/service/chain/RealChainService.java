package com.medical.device.service.chain;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.device.common.TraceConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Map;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "chain", name = "mock", havingValue = "false")
public class RealChainService implements ChainService {

    private final WeBaseFrontClient weBaseFrontClient;
    private final ObjectMapper objectMapper;

    @Override
    public ChainResult registerDevice(String deviceCode, String eventType, String dataHash,
                                      String operator, LocalDateTime timestamp) {
        return invoke("registerDevice", deviceCode, eventType, dataHash, operator, timestamp);
    }

    @Override
    public ChainResult addFlowRecord(String deviceCode, String eventType, String dataHash,
                                     String operator, LocalDateTime timestamp) {
        return invoke("addFlowRecord", deviceCode, eventType, dataHash, operator, timestamp);
    }

    private ChainResult invoke(String functionName, String deviceCode, String eventType, String dataHash,
                               String operator, LocalDateTime timestamp) {
        try {
            long epochSecond = timestamp.atZone(ZoneId.systemDefault()).toEpochSecond();
            Map<String, Object> result = weBaseFrontClient.sendTransaction(functionName,
                    Arrays.asList(deviceCode, eventType, dataHash, operator, String.valueOf(epochSecond)));
            String txHash = stringValue(result.getOrDefault("transactionHash", result.get("txHash")));
            Long blockNumber = parseBlockNumber(result.get("blockNumber"));
            return new ChainResult(txHash, blockNumber, TraceConstants.ChainStatus.CHAIN_SUCCESS,
                    objectMapper.writeValueAsString(result));
        } catch (Exception e) {
            return new ChainResult("", 0L, TraceConstants.ChainStatus.CHAIN_FAILED, e.getMessage());
        }
    }

    private String stringValue(Object value) {
        return value == null ? "" : value.toString();
    }

    private Long parseBlockNumber(Object value) {
        if (value == null) {
            return 0L;
        }
        String text = value.toString().trim();
        if (text.isEmpty()) {
            return 0L;
        }
        try {
            if (text.startsWith("0x") || text.startsWith("0X")) {
                return Long.parseLong(text.substring(2), 16);
            }
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            return 0L;
        }
    }
}
