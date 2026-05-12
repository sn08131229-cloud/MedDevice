package com.medical.device.controller;

import com.medical.device.common.Result;
import com.medical.device.entity.Device;
import com.medical.device.entity.FlowRecord;
import com.medical.device.entity.User;
import com.medical.device.service.CurrentUserService;
import com.medical.device.service.DeviceService;
import com.medical.device.service.FlowRecordService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;
    private final FlowRecordService flowRecordService;
    private final CurrentUserService currentUserService;

    @GetMapping("/devices")
    public Result<List<Device>> list(@RequestParam(required = false) String keyword,
                                     @RequestParam(required = false) String status) {
        return Result.success(deviceService.list(keyword, status, currentUserService.currentUser()));
    }

    @PostMapping("/devices")
    @PreAuthorize("hasAnyRole('ADMIN','SUPPLIER')")
    public Result<Device> create(@RequestBody @Validated DeviceCreateRequest request) {
        DeviceService.CreateDeviceCommand command = new DeviceService.CreateDeviceCommand();
        command.setDeviceCode(request.getDeviceCode());
        command.setDeviceName(request.getDeviceName());
        command.setDeviceType(request.getDeviceType());
        command.setModel(request.getModel());
        command.setManufacturer(request.getManufacturer());
        command.setSupplierId(request.getSupplierId());
        command.setBatchNo(request.getBatchNo());
        command.setSerialNo(request.getSerialNo());
        command.setProductionDate(request.getProductionDate());
        command.setValidUntil(request.getValidUntil());
        command.setMaintenanceStatus(request.getMaintenanceStatus());
        return Result.success(deviceService.register(command, currentUserService.currentUser()));
    }

    @GetMapping("/devices/{deviceCode}")
    public Result<Device> detail(@PathVariable String deviceCode) {
        return Result.success(deviceService.getByCode(deviceCode));
    }

    @GetMapping("/devices/{deviceCode}/flows")
    public Result<List<FlowRecord>> flows(@PathVariable String deviceCode) {
        deviceService.getByCode(deviceCode);
        return Result.success(flowRecordService.list(deviceCode, null, null, null, null, null));
    }

    @Data
    public static class DeviceCreateRequest {
        @NotBlank(message = "设备编号不能为空")
        private String deviceCode;
        @NotBlank(message = "设备名称不能为空")
        private String deviceName;
        private String deviceType;
        private String model;
        @NotBlank(message = "生产方名称不能为空")
        private String manufacturer;
        private Long supplierId;
        private String batchNo;
        private String serialNo;
        private LocalDate productionDate;
        private LocalDate validUntil;
        private String maintenanceStatus;
    }
}
