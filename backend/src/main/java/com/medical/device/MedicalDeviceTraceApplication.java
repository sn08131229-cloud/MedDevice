package com.medical.device;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.medical.device.mapper")
public class MedicalDeviceTraceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MedicalDeviceTraceApplication.class, args);
    }
}
