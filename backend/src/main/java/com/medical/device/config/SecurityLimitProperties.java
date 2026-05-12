package com.medical.device.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "security.limits")
public class SecurityLimitProperties {

    private Limit login = new Limit();
    private Limit ai = new Limit();

    @Data
    public static class Limit {

        private int capacity = 10;
        private int windowSeconds = 60;
    }
}
