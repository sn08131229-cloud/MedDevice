package com.medical.device.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.medical.device.common.BizException;
import com.medical.device.common.TraceConstants;
import com.medical.device.entity.Device;
import com.medical.device.entity.Organization;
import com.medical.device.entity.PurchaseOrder;
import com.medical.device.entity.User;
import com.medical.device.mapper.DeviceMapper;
import com.medical.device.mapper.PurchaseOrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PurchaseService {

    private final PurchaseOrderMapper purchaseOrderMapper;
    private final DeviceMapper deviceMapper;
    private final DeviceService deviceService;
    private final OrganizationService organizationService;
    private final FlowRecordService flowRecordService;

    public List<PurchaseOrder> list(User user) {
        LambdaQueryWrapper<PurchaseOrder> wrapper = new LambdaQueryWrapper<>();
        if (TraceConstants.Role.SUPPLIER.equals(user.getRole())) {
            wrapper.eq(PurchaseOrder::getSupplierId, user.getOrgId());
        } else if (TraceConstants.Role.HOSPITAL.equals(user.getRole())) {
            wrapper.eq(PurchaseOrder::getHospitalId, user.getOrgId());
        }
        wrapper.orderByDesc(PurchaseOrder::getUpdatedAt).orderByDesc(PurchaseOrder::getOrderId);
        return purchaseOrderMapper.selectList(wrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseOrder apply(String deviceCode, String remark, User operator) {
        requireRole(operator, TraceConstants.Role.HOSPITAL, "只有医院可以发起采购申请");
        Device device = deviceService.getByCode(deviceCode);
        if (TraceConstants.DeviceStatus.NOT_PURCHASABLE.contains(device.getStatus())) {
            throw new BizException("该设备当前状态不能采购");
        }
        Long active = purchaseOrderMapper.selectCount(new LambdaQueryWrapper<PurchaseOrder>()
                .eq(PurchaseOrder::getDeviceCode, deviceCode)
                .in(PurchaseOrder::getStatus, Arrays.asList(
                        TraceConstants.PurchaseStatus.APPLIED,
                        TraceConstants.PurchaseStatus.APPROVED,
                        TraceConstants.PurchaseStatus.RECEIVED)));
        if (active > 0) {
            throw new BizException("该设备已存在采购链路，不能重复采购");
        }

        Organization supplier = organizationService.getRequired(device.getSupplierId());
        Organization hospital = organizationService.getRequired(operator.getOrgId());
        LocalDateTime now = LocalDateTime.now().withNano(0);
        PurchaseOrder order = new PurchaseOrder();
        order.setDeviceId(device.getDeviceId());
        order.setDeviceCode(device.getDeviceCode());
        order.setSupplierId(supplier.getOrgId());
        order.setSupplierName(supplier.getOrgName());
        order.setHospitalId(hospital.getOrgId());
        order.setHospitalName(hospital.getOrgName());
        order.setApplyTime(now);
        order.setStatus(TraceConstants.PurchaseStatus.APPLIED);
        order.setRemark(remark == null ? "" : remark);
        order.setCreatedAt(now);
        order.setUpdatedAt(now);
        purchaseOrderMapper.insert(order);

        flowRecordService.createFlow(device, TraceConstants.EventType.PURCHASE_APPLY, hospital, supplier, operator,
                order.getOrderId(), TraceConstants.BusinessType.PURCHASE, order.getRemark());
        return order;
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseOrder approve(Long orderId, String remark, User operator) {
        PurchaseOrder order = getRequired(orderId);
        requireSupplierOwner(order, operator);
        if (!TraceConstants.PurchaseStatus.APPLIED.equals(order.getStatus())) {
            throw new BizException("只有采购申请状态可以审批通过");
        }
        Device device = deviceService.getByCode(order.getDeviceCode());
        if (TraceConstants.DeviceStatus.NOT_PURCHASABLE.contains(device.getStatus())) {
            throw new BizException("设备当前状态不能审批采购");
        }
        order.setStatus(TraceConstants.PurchaseStatus.APPROVED);
        order.setApproveTime(LocalDateTime.now().withNano(0));
        order.setRemark(mergeRemark(order.getRemark(), remark));
        order.setUpdatedAt(LocalDateTime.now().withNano(0));
        purchaseOrderMapper.updateById(order);

        Organization supplier = organizationService.getRequired(order.getSupplierId());
        Organization hospital = organizationService.getRequired(order.getHospitalId());
        flowRecordService.createFlow(device, TraceConstants.EventType.PURCHASE_APPROVE, supplier, hospital, operator,
                order.getOrderId(), TraceConstants.BusinessType.PURCHASE, remark);
        return order;
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseOrder reject(Long orderId, String remark, User operator) {
        PurchaseOrder order = getRequired(orderId);
        requireSupplierOwner(order, operator);
        if (!TraceConstants.PurchaseStatus.APPLIED.equals(order.getStatus())) {
            throw new BizException("只有采购申请状态可以拒绝");
        }
        Device device = deviceService.getByCode(order.getDeviceCode());
        order.setStatus(TraceConstants.PurchaseStatus.REJECTED);
        order.setApproveTime(LocalDateTime.now().withNano(0));
        order.setRemark(mergeRemark(order.getRemark(), remark));
        order.setUpdatedAt(LocalDateTime.now().withNano(0));
        purchaseOrderMapper.updateById(order);

        Organization supplier = organizationService.getRequired(order.getSupplierId());
        Organization hospital = organizationService.getRequired(order.getHospitalId());
        flowRecordService.createFlow(device, TraceConstants.EventType.PURCHASE_REJECT, supplier, hospital, operator,
                order.getOrderId(), TraceConstants.BusinessType.PURCHASE, remark);
        return order;
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseOrder receive(Long orderId, String remark, User operator) {
        PurchaseOrder order = getRequired(orderId);
        if (!TraceConstants.Role.HOSPITAL.equals(operator.getRole()) || !operator.getOrgId().equals(order.getHospitalId())) {
            throw new BizException(403, "只有采购医院可以确认收货");
        }
        if (!TraceConstants.PurchaseStatus.APPROVED.equals(order.getStatus())) {
            throw new BizException("未审批通过的采购单不能确认收货");
        }
        Device device = deviceService.getByCode(order.getDeviceCode());
        Organization supplier = organizationService.getRequired(order.getSupplierId());
        Organization hospital = organizationService.getRequired(order.getHospitalId());
        LocalDateTime now = LocalDateTime.now().withNano(0);

        order.setStatus(TraceConstants.PurchaseStatus.RECEIVED);
        order.setReceiveTime(now);
        order.setRemark(mergeRemark(order.getRemark(), remark));
        order.setUpdatedAt(now);
        purchaseOrderMapper.updateById(order);

        device.setCurrentOwnerOrgId(hospital.getOrgId());
        device.setCurrentOwnerOrgName(hospital.getOrgName());
        device.setCurrentHolderOrgId(hospital.getOrgId());
        device.setCurrentHolderOrgName(hospital.getOrgName());
        device.setStatus(TraceConstants.DeviceStatus.IN_STOCK);
        device.setUpdatedAt(now);
        deviceMapper.updateById(device);

        flowRecordService.createFlow(device, TraceConstants.EventType.PURCHASE_RECEIVE, supplier, hospital, operator,
                order.getOrderId(), TraceConstants.BusinessType.PURCHASE, remark);
        return order;
    }

    private PurchaseOrder getRequired(Long orderId) {
        PurchaseOrder order = purchaseOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException(404, "采购单不存在");
        }
        return order;
    }

    private void requireSupplierOwner(PurchaseOrder order, User operator) {
        if (!TraceConstants.Role.SUPPLIER.equals(operator.getRole()) || !operator.getOrgId().equals(order.getSupplierId())) {
            throw new BizException(403, "只有对应供应商可以处理该采购申请");
        }
    }

    private void requireRole(User operator, String role, String message) {
        if (!role.equals(operator.getRole())) {
            throw new BizException(403, message);
        }
    }

    private String mergeRemark(String oldRemark, String newRemark) {
        if (newRemark == null || newRemark.isBlank()) {
            return oldRemark == null ? "" : oldRemark;
        }
        if (oldRemark == null || oldRemark.isBlank()) {
            return newRemark;
        }
        return oldRemark + "；" + newRemark;
    }
}
