package com.medical.device;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.medical.device.common.BizException;
import com.medical.device.common.TraceConstants;
import com.medical.device.entity.BorrowOrder;
import com.medical.device.entity.Device;
import com.medical.device.entity.FlowRecord;
import com.medical.device.entity.PurchaseOrder;
import com.medical.device.entity.User;
import com.medical.device.mapper.UserMapper;
import com.medical.device.service.BorrowService;
import com.medical.device.service.DeviceService;
import com.medical.device.service.FlowRecordService;
import com.medical.device.service.PurchaseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class TraceWorkflowTests {

    @Autowired
    private DeviceService deviceService;
    @Autowired
    private PurchaseService purchaseService;
    @Autowired
    private BorrowService borrowService;
    @Autowired
    private FlowRecordService flowRecordService;
    @Autowired
    private UserMapper userMapper;

    @Test
    void fullTraceWorkflowAndStateGuards() {
        User supplier = user("supplier1");
        User hospitalA = user("hospitalA");
        User hospitalB = user("hospitalB");

        DeviceService.CreateDeviceCommand command = new DeviceService.CreateDeviceCommand();
        command.setDeviceCode("TEST-DEVICE-001");
        command.setDeviceName("测试移动 DR");
        command.setDeviceType("影像设备");
        command.setModel("T-DR-1");
        command.setManufacturer("测试制造厂");
        command.setBatchNo("BATCH-TEST-001");
        command.setSerialNo("SN-TEST-001");
        command.setProductionDate(LocalDate.of(2026, 5, 1));

        Device device = deviceService.register(command, supplier);
        assertThat(device.getStatus()).isEqualTo(TraceConstants.DeviceStatus.SUPPLIED);

        assertThatThrownBy(() -> deviceService.register(command, supplier))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("设备编号已存在");

        PurchaseOrder purchase = purchaseService.apply("TEST-DEVICE-001", "测试采购", hospitalA);
        assertThat(purchase.getStatus()).isEqualTo(TraceConstants.PurchaseStatus.APPLIED);

        assertThatThrownBy(() -> purchaseService.receive(purchase.getOrderId(), "跳步收货", hospitalA))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("未审批通过");

        purchaseService.approve(purchase.getOrderId(), "同意供货", supplier);
        purchaseService.receive(purchase.getOrderId(), "确认入库", hospitalA);
        Device stocked = deviceService.getByCode("TEST-DEVICE-001");
        assertThat(stocked.getCurrentOwnerOrgId()).isEqualTo(hospitalA.getOrgId());
        assertThat(stocked.getCurrentHolderOrgId()).isEqualTo(hospitalA.getOrgId());
        assertThat(stocked.getStatus()).isEqualTo(TraceConstants.DeviceStatus.IN_STOCK);

        BorrowOrder borrow = borrowService.apply("TEST-DEVICE-001", hospitalA.getOrgId(),
                "跨院借用测试", LocalDate.of(2026, 5, 20), hospitalB);
        assertThat(borrow.getStatus()).isEqualTo(TraceConstants.BorrowStatus.APPLIED);

        assertThatThrownBy(() -> borrowService.lend(borrow.getBorrowId(), "跳步借出", hospitalA))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("未审批通过");

        borrowService.approve(borrow.getBorrowId(), "同意借用", hospitalA);
        borrowService.lend(borrow.getBorrowId(), "确认发出", hospitalA);
        borrowService.receive(borrow.getBorrowId(), "确认收到", hospitalB);
        borrowService.returnApply(borrow.getBorrowId(), "申请归还", hospitalB);
        borrowService.returnConfirm(borrow.getBorrowId(), "确认归还", hospitalA);

        Device returned = deviceService.getByCode("TEST-DEVICE-001");
        assertThat(returned.getCurrentOwnerOrgId()).isEqualTo(hospitalA.getOrgId());
        assertThat(returned.getCurrentHolderOrgId()).isEqualTo(hospitalA.getOrgId());
        assertThat(returned.getStatus()).isEqualTo(TraceConstants.DeviceStatus.RETURNED);

        List<FlowRecord> flows = flowRecordService.list("TEST-DEVICE-001", null, null, null, null, null);
        assertThat(flows).hasSize(10);
        assertThat(flows).allSatisfy(flow -> {
            assertThat(flow.getDataHash()).hasSize(64);
            assertThat(flow.getTxHash()).startsWith("0x").hasSize(66);
        });
        FlowRecord byTxHash = flowRecordService.getByTxHash(flows.get(0).getTxHash());
        assertThat(byTxHash.getDeviceCode()).isEqualTo("TEST-DEVICE-001");
        assertThat(flowRecordService.verify(flows.get(0).getFlowId())).isTrue();
    }

    private User user(String username) {
        return userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
    }
}
