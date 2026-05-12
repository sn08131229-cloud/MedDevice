package com.medical.device.service.chain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChainResult {

    private String txHash;
    private Long blockNumber;
    private String chainStatus;
    private String rawResult;
}
