package com.medical.device.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.medical.device.common.BizException;
import com.medical.device.common.TraceConstants;
import com.medical.device.entity.Device;
import com.medical.device.entity.Organization;
import com.medical.device.entity.User;
import com.medical.device.mapper.DeviceMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceMapper deviceMapper;
    private final OrganizationService organizationService;
    private final FlowRecordService flowRecordService;

    public List<Device> list(String keyword, String status, User user) {
        LambdaQueryWrapper<Device> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(Device::getDeviceCode, keyword)
                    .or().like(Device::getDeviceName, keyword)
                    .or().like(Device::getBatchNo, keyword));
        }
        if (status != null && !status.isBlank()) {
            wrapper.eq(Device::getStatus, status);
        }
        if (TraceConstants.Role.SUPPLIER.equals(user.getRole())) {
            wrapper.eq(Device::getSupplierId, user.getOrgId());
        }
        wrapper.orderByDesc(Device::getUpdatedAt).orderByDesc(Device::getDeviceId);
        return deviceMapper.selectList(wrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    public Device register(CreateDeviceCommand command, User operator) {
        if (!TraceConstants.Role.SUPPLIER.equals(operator.getRole())
                && !TraceConstants.Role.ADMIN.equals(operator.getRole())) {
            throw new BizException(403, "只有供应商或管理员可以登记设备");
        }
        Long exists = deviceMapper.selectCount(new LambdaQueryWrapper<Device>()
                .eq(Device::getDeviceCode, command.getDeviceCode()));
        if (exists > 0) {
            throw new BizException("设备编号已存在");
        }

        Long supplierId = TraceConstants.Role.SUPPLIER.equals(operator.getRole())
                ? operator.getOrgId() : command.getSupplierId();
        if (supplierId == null) {
            throw new BizException("管理员登记设备时必须选择供应商");
        }
        Organization supplier = organizationService.getRequired(supplierId);
        if (!TraceConstants.OrgType.SUPPLIER.equals(supplier.getOrgType())) {
            throw new BizException("供应商机构类型不正确");
        }

        LocalDateTime now = LocalDateTime.now().withNano(0);
        Device device = new Device();
        device.setDeviceCode(command.getDeviceCode());
        device.setDeviceName(command.getDeviceName());
        device.setDeviceType(command.getDeviceType());
        device.setModel(command.getModel());
        device.setManufacturer(command.getManufacturer());
        device.setSupplierId(supplier.getOrgId());
        device.setSupplierName(supplier.getOrgName());
        device.setBatchNo(command.getBatchNo());
        device.setSerialNo(command.getSerialNo());
        device.setProductionDate(command.getProductionDate());
        device.setValidUntil(command.getValidUntil());
        device.setCurrentOwnerOrgId(supplier.getOrgId());
        device.setCurrentOwnerOrgName(supplier.getOrgName());
        device.setCurrentHolderOrgId(supplier.getOrgId());
        device.setCurrentHolderOrgName(supplier.getOrgName());
        device.setStatus(TraceConstants.DeviceStatus.SUPPLIED);
        device.setMaintenanceStatus(command.getMaintenanceStatus() == null ? "NORMAL" : command.getMaintenanceStatus());
        device.setCreatedAt(now);
        device.setUpdatedAt(now);
        deviceMapper.insert(device);

        flowRecordService.createFlow(device, TraceConstants.EventType.DEVICE_REGISTER, supplier, supplier, operator,
                device.getDeviceId(), TraceConstants.BusinessType.DEVICE, "供应商登记设备");
        return device;
    }

    public Device getByCode(String deviceCode) {
        Device device = deviceMapper.selectOne(new LambdaQueryWrapper<Device>().eq(Device::getDeviceCode, deviceCode));
        if (device == null) {
            throw new BizException(404, "设备不存在");
        }
        return device;
    }

    @Data
    public static class CreateDeviceCommand {
        private String deviceCode;
        private String deviceName;
        private String deviceType;
        private String model;
        private String manufacturer;
        private Long supplierId;
        private String batchNo;
        private String serialNo;
        private LocalDate productionDate;
        private LocalDate validUntil;
        private String maintenanceStatus;
    }
}
