package com.medical.device.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "chain")
public class ChainProperties {

    private boolean enabled = true;
    private boolean mock = true;
    private String webaseFrontUrl = "http://VM_IP:5002/WeBASE-Front";
    private Integer groupId = 1;
    private String userAddress = "";
    private String contractAddress = "";
    private String contractName = "DeviceTrace";
    private String abiPath = "classpath:contract/DeviceTrace.abi";
    private int timeoutSeconds = 30;
}
