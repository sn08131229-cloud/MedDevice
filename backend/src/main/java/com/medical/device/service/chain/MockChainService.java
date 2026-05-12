package com.medical.device.service.chain;

import com.medical.device.common.TraceConstants;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@ConditionalOnProperty(prefix = "chain", name = "mock", havingValue = "true", matchIfMissing = true)
public class MockChainService implements ChainService {

    private static final char[] HEX = "0123456789abcdef".toCharArray();
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public ChainResult registerDevice(String deviceCode, String eventType, String dataHash,
                                      String operator, LocalDateTime timestamp) {
        return mockResult();
    }

    @Override
    public ChainResult addFlowRecord(String deviceCode, String eventType, String dataHash,
                                     String operator, LocalDateTime timestamp) {
        return mockResult();
    }

    private ChainResult mockResult() {
        return new ChainResult(randomTxHash(), Math.abs(secureRandom.nextLong() % 500000L) + 1,
                TraceConstants.ChainStatus.MOCK_SUCCESS, "{\"mock\":true}");
    }

    private String randomTxHash() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        char[] out = new char[64];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xff;
            out[i * 2] = HEX[v >>> 4];
            out[i * 2 + 1] = HEX[v & 0x0f];
        }
        return "0x" + new String(out);
    }
}
