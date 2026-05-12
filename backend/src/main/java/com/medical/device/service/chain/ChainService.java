package com.medical.device.service.chain;

import java.time.LocalDateTime;

public interface ChainService {

    ChainResult registerDevice(String deviceCode, String eventType, String dataHash,
                               String operator, LocalDateTime timestamp);

    ChainResult addFlowRecord(String deviceCode, String eventType, String dataHash,
                              String operator, LocalDateTime timestamp);
}
