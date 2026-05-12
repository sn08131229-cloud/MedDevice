package com.medical.device.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.medical.device.common.BizException;
import com.medical.device.common.TraceConstants;
import com.medical.device.entity.BorrowOrder;
import com.medical.device.entity.Device;
import com.medical.device.entity.Organization;
import com.medical.device.entity.User;
import com.medical.device.mapper.BorrowOrderMapper;
import com.medical.device.mapper.DeviceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BorrowService {

    private final BorrowOrderMapper borrowOrderMapper;
    private final DeviceMapper deviceMapper;
    private final DeviceService deviceService;
    private final OrganizationService organizationService;
    private final FlowRecordService flowRecordService;

    public List<BorrowOrder> list(User user) {
        LambdaQueryWrapper<BorrowOrder> wrapper = new LambdaQueryWrapper<>();
        if (TraceConstants.Role.HOSPITAL.equals(user.getRole())) {
            wrapper.and(w -> w.eq(BorrowOrder::getLenderHospitalId, user.getOrgId())
                    .or().eq(BorrowOrder::getBorrowerHospitalId, user.getOrgId()));
        }
        wrapper.orderByDesc(BorrowOrder::getUpdatedAt).orderByDesc(BorrowOrder::getBorrowId);
        return borrowOrderMapper.selectList(wrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    public BorrowOrder apply(String deviceCode, Long lenderHospitalId, String reason,
                             LocalDate expectedReturnDate, User operator) {
        requireHospital(operator, "只有医院可以发起借用申请");
        Device device = deviceService.getByCode(deviceCode);
        if (TraceConstants.DeviceStatus.NOT_BORROWABLE.contains(device.getStatus())) {
            throw new BizException("该设备当前状态不能借出");
        }
        if (!device.getCurrentHolderOrgId().equals(lenderHospitalId)) {
            throw new BizException("只有设备当前持有方可以作为借出医院");
        }
        if (operator.getOrgId().equals(lenderHospitalId)) {
            throw new BizException("借入医院不能与借出医院相同");
        }
        Long active = borrowOrderMapper.selectCount(new LambdaQueryWrapper<BorrowOrder>()
                .eq(BorrowOrder::getDeviceCode, deviceCode)
                .in(BorrowOrder::getStatus, Arrays.asList(
                        TraceConstants.BorrowStatus.APPLIED,
                        TraceConstants.BorrowStatus.APPROVED,
                        TraceConstants.BorrowStatus.LENT_OUT,
                        TraceConstants.BorrowStatus.RECEIVED,
                        TraceConstants.BorrowStatus.RETURN_APPLIED)));
        if (active > 0) {
            throw new BizException("该设备已有未完成借用单");
        }

        Organization lender = organizationService.getRequired(lenderHospitalId);
        Organization borrower = organizationService.getRequired(operator.getOrgId());
        if (!TraceConstants.OrgType.HOSPITAL.equals(lender.getOrgType())) {
            throw new BizException("借出方必须是医院");
        }
        LocalDateTime now = LocalDateTime.now().withNano(0);
        BorrowOrder order = new BorrowOrder();
        order.setDeviceId(device.getDeviceId());
        order.setDeviceCode(device.getDeviceCode());
        order.setLenderHospitalId(lender.getOrgId());
        order.setLenderHospitalName(lender.getOrgName());
        order.setBorrowerHospitalId(borrower.getOrgId());
        order.setBorrowerHospitalName(borrower.getOrgName());
        order.setReason(reason == null ? "" : reason);
        order.setExpectedReturnDate(expectedReturnDate);
        order.setApplyTime(now);
        order.setStatus(TraceConstants.BorrowStatus.APPLIED);
        order.setRemark("");
        order.setCreatedAt(now);
        order.setUpdatedAt(now);
        borrowOrderMapper.insert(order);

        device.setStatus(TraceConstants.DeviceStatus.BORROW_APPLYING);
        device.setUpdatedAt(now);
        deviceMapper.updateById(device);

        flowRecordService.createFlow(device, TraceConstants.EventType.BORROW_APPLY, borrower, lender, operator,
                order.getBorrowId(), TraceConstants.BusinessType.BORROW, order.getReason());
        return order;
    }

    @Transactional(rollbackFor = Exception.class)
    public BorrowOrder approve(Long borrowId, String remark, User operator) {
        BorrowOrder order = getRequired(borrowId);
        requireLender(order, operator, "只有借出医院可以审批借用申请");
        if (!TraceConstants.BorrowStatus.APPLIED.equals(order.getStatus())) {
            throw new BizException("只有借用申请状态可以审批通过");
        }
        Device device = deviceService.getByCode(order.getDeviceCode());
        LocalDateTime now = LocalDateTime.now().withNano(0);
        order.setStatus(TraceConstants.BorrowStatus.APPROVED);
        order.setApproveTime(now);
        order.setRemark(mergeRemark(order.getRemark(), remark));
        order.setUpdatedAt(now);
        borrowOrderMapper.updateById(order);

        Organization lender = organizationService.getRequired(order.getLenderHospitalId());
        Organization borrower = organizationService.getRequired(order.getBorrowerHospitalId());
        flowRecordService.createFlow(device, TraceConstants.EventType.BORROW_APPROVE, lender, borrower, operator,
                order.getBorrowId(), TraceConstants.BusinessType.BORROW, remark);
        return order;
    }

    @Transactional(rollbackFor = Exception.class)
    public BorrowOrder reject(Long borrowId, String remark, User operator) {
        BorrowOrder order = getRequired(borrowId);
        requireLender(order, operator, "只有借出医院可以拒绝借用申请");
        if (!TraceConstants.BorrowStatus.APPLIED.equals(order.getStatus())) {
            throw new BizException("只有借用申请状态可以拒绝");
        }
        Device device = deviceService.getByCode(order.getDeviceCode());
        LocalDateTime now = LocalDateTime.now().withNano(0);
        order.setStatus(TraceConstants.BorrowStatus.REJECTED);
        order.setApproveTime(now);
        order.setRemark(mergeRemark(order.getRemark(), remark));
        order.setUpdatedAt(now);
        borrowOrderMapper.updateById(order);

        device.setStatus(TraceConstants.DeviceStatus.IN_STOCK);
        device.setUpdatedAt(now);
        deviceMapper.updateById(device);

        Organization lender = organizationService.getRequired(order.getLenderHospitalId());
        Organization borrower = organizationService.getRequired(order.getBorrowerHospitalId());
        flowRecordService.createFlow(device, TraceConstants.EventType.BORROW_REJECT, lender, borrower, operator,
                order.getBorrowId(), TraceConstants.BusinessType.BORROW, remark);
        return order;
    }

    @Transactional(rollbackFor = Exception.class)
    public BorrowOrder lend(Long borrowId, String remark, User operator) {
        BorrowOrder order = getRequired(borrowId);
        requireLender(order, operator, "只有借出医院可以确认借出");
        if (!TraceConstants.BorrowStatus.APPROVED.equals(order.getStatus())) {
            throw new BizException("未审批通过不能确认借出");
        }
        Device device = deviceService.getByCode(order.getDeviceCode());
        Organization lender = organizationService.getRequired(order.getLenderHospitalId());
        Organization borrower = organizationService.getRequired(order.getBorrowerHospitalId());
        LocalDateTime now = LocalDateTime.now().withNano(0);

        order.setStatus(TraceConstants.BorrowStatus.LENT_OUT);
        order.setLendTime(now);
        order.setRemark(mergeRemark(order.getRemark(), remark));
        order.setUpdatedAt(now);
        borrowOrderMapper.updateById(order);

        device.setCurrentHolderOrgId(borrower.getOrgId());
        device.setCurrentHolderOrgName(borrower.getOrgName());
        device.setStatus(TraceConstants.DeviceStatus.BORROWED);
        device.setUpdatedAt(now);
        deviceMapper.updateById(device);

        flowRecordService.createFlow(device, TraceConstants.EventType.DEVICE_LEND_OUT, lender, borrower, operator,
                order.getBorrowId(), TraceConstants.BusinessType.BORROW, remark);
        return order;
    }

    @Transactional(rollbackFor = Exception.class)
    public BorrowOrder receive(Long borrowId, String remark, User operator) {
        BorrowOrder order = getRequired(borrowId);
        requireBorrower(order, operator, "只有借入医院可以确认收到");
        if (!TraceConstants.BorrowStatus.LENT_OUT.equals(order.getStatus())) {
            throw new BizException("未确认借出不能确认收到");
        }
        Device device = deviceService.getByCode(order.getDeviceCode());
        Organization lender = organizationService.getRequired(order.getLenderHospitalId());
        Organization borrower = organizationService.getRequired(order.getBorrowerHospitalId());
        LocalDateTime now = LocalDateTime.now().withNano(0);
        order.setStatus(TraceConstants.BorrowStatus.RECEIVED);
        order.setReceiveTime(now);
        order.setRemark(mergeRemark(order.getRemark(), remark));
        order.setUpdatedAt(now);
        borrowOrderMapper.updateById(order);

        device.setCurrentHolderOrgId(borrower.getOrgId());
        device.setCurrentHolderOrgName(borrower.getOrgName());
        device.setStatus(TraceConstants.DeviceStatus.BORROWED);
        device.setUpdatedAt(now);
        deviceMapper.updateById(device);

        flowRecordService.createFlow(device, TraceConstants.EventType.BORROW_RECEIVE, lender, borrower, operator,
                order.getBorrowId(), TraceConstants.BusinessType.BORROW, remark);
        return order;
    }

    @Transactional(rollbackFor = Exception.class)
    public BorrowOrder returnApply(Long borrowId, String remark, User operator) {
        BorrowOrder order = getRequired(borrowId);
        requireBorrower(order, operator, "只有借入医院可以发起归还");
        if (!TraceConstants.BorrowStatus.RECEIVED.equals(order.getStatus())) {
            throw new BizException("未确认收到不能发起归还");
        }
        Device device = deviceService.getByCode(order.getDeviceCode());
        Organization lender = organizationService.getRequired(order.getLenderHospitalId());
        Organization borrower = organizationService.getRequired(order.getBorrowerHospitalId());
        LocalDateTime now = LocalDateTime.now().withNano(0);
        order.setStatus(TraceConstants.BorrowStatus.RETURN_APPLIED);
        order.setReturnApplyTime(now);
        order.setRemark(mergeRemark(order.getRemark(), remark));
        order.setUpdatedAt(now);
        borrowOrderMapper.updateById(order);

        device.setStatus(TraceConstants.DeviceStatus.RETURNING);
        device.setUpdatedAt(now);
        deviceMapper.updateById(device);

        flowRecordService.createFlow(device, TraceConstants.EventType.RETURN_APPLY, borrower, lender, operator,
                order.getBorrowId(), TraceConstants.BusinessType.BORROW, remark);
        return order;
    }

    @Transactional(rollbackFor = Exception.class)
    public BorrowOrder returnConfirm(Long borrowId, String remark, User operator) {
        BorrowOrder order = getRequired(borrowId);
        requireLender(order, operator, "只有借出医院可以确认归还");
        if (!TraceConstants.BorrowStatus.RETURN_APPLIED.equals(order.getStatus())) {
            throw new BizException("未发起归还不能确认归还");
        }
        Device device = deviceService.getByCode(order.getDeviceCode());
        Organization lender = organizationService.getRequired(order.getLenderHospitalId());
        Organization borrower = organizationService.getRequired(order.getBorrowerHospitalId());
        LocalDateTime now = LocalDateTime.now().withNano(0);
        order.setStatus(TraceConstants.BorrowStatus.RETURN_CONFIRMED);
        order.setReturnConfirmTime(now);
        order.setRemark(mergeRemark(order.getRemark(), remark));
        order.setUpdatedAt(now);
        borrowOrderMapper.updateById(order);

        device.setCurrentHolderOrgId(lender.getOrgId());
        device.setCurrentHolderOrgName(lender.getOrgName());
        device.setStatus(TraceConstants.DeviceStatus.RETURNED);
        device.setUpdatedAt(now);
        deviceMapper.updateById(device);

        flowRecordService.createFlow(device, TraceConstants.EventType.RETURN_CONFIRM, borrower, lender, operator,
                order.getBorrowId(), TraceConstants.BusinessType.BORROW, remark);
        return order;
    }

    private BorrowOrder getRequired(Long borrowId) {
        BorrowOrder order = borrowOrderMapper.selectById(borrowId);
        if (order == null) {
            throw new BizException(404, "借用单不存在");
        }
        return order;
    }

    private void requireHospital(User operator, String message) {
        if (!TraceConstants.Role.HOSPITAL.equals(operator.getRole())) {
            throw new BizException(403, message);
        }
    }

    private void requireLender(BorrowOrder order, User operator, String message) {
        requireHospital(operator, message);
        if (!operator.getOrgId().equals(order.getLenderHospitalId())) {
            throw new BizException(403, message);
        }
    }

    private void requireBorrower(BorrowOrder order, User operator, String message) {
        requireHospital(operator, message);
        if (!operator.getOrgId().equals(order.getBorrowerHospitalId())) {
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
