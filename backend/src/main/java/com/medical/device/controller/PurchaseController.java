package com.medical.device.controller;

import com.medical.device.common.Result;
import com.medical.device.entity.PurchaseOrder;
import com.medical.device.service.CurrentUserService;
import com.medical.device.service.PurchaseService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseService purchaseService;
    private final CurrentUserService currentUserService;

    @GetMapping("/purchase/list")
    public Result<List<PurchaseOrder>> list() {
        return Result.success(purchaseService.list(currentUserService.currentUser()));
    }

    @PostMapping("/purchase/apply")
    @PreAuthorize("hasRole('HOSPITAL')")
    public Result<PurchaseOrder> apply(@RequestBody PurchaseActionRequest request) {
        return Result.success(purchaseService.apply(request.getDeviceCode(), request.getRemark(), currentUserService.currentUser()));
    }

    @PostMapping("/purchase/approve")
    @PreAuthorize("hasRole('SUPPLIER')")
    public Result<PurchaseOrder> approve(@RequestBody PurchaseActionRequest request) {
        return Result.success(purchaseService.approve(request.getOrderId(), request.getRemark(), currentUserService.currentUser()));
    }

    @PostMapping("/purchase/reject")
    @PreAuthorize("hasRole('SUPPLIER')")
    public Result<PurchaseOrder> reject(@RequestBody PurchaseActionRequest request) {
        return Result.success(purchaseService.reject(request.getOrderId(), request.getRemark(), currentUserService.currentUser()));
    }

    @PostMapping("/purchase/receive")
    @PreAuthorize("hasRole('HOSPITAL')")
    public Result<PurchaseOrder> receive(@RequestBody PurchaseActionRequest request) {
        return Result.success(purchaseService.receive(request.getOrderId(), request.getRemark(), currentUserService.currentUser()));
    }

    @Data
    public static class PurchaseActionRequest {
        private Long orderId;
        private String deviceCode;
        private String remark;
    }
}
