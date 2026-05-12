package com.medical.device.controller;

import com.medical.device.common.Result;
import com.medical.device.entity.BorrowOrder;
import com.medical.device.service.BorrowService;
import com.medical.device.service.CurrentUserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowService borrowService;
    private final CurrentUserService currentUserService;

    @GetMapping("/borrow/list")
    public Result<List<BorrowOrder>> list() {
        return Result.success(borrowService.list(currentUserService.currentUser()));
    }

    @PostMapping("/borrow/apply")
    @PreAuthorize("hasRole('HOSPITAL')")
    public Result<BorrowOrder> apply(@RequestBody BorrowActionRequest request) {
        return Result.success(borrowService.apply(request.getDeviceCode(), request.getLenderHospitalId(),
                request.getReason(), request.getExpectedReturnDate(), currentUserService.currentUser()));
    }

    @PostMapping("/borrow/approve")
    @PreAuthorize("hasRole('HOSPITAL')")
    public Result<BorrowOrder> approve(@RequestBody BorrowActionRequest request) {
        return Result.success(borrowService.approve(request.getBorrowId(), request.getRemark(), currentUserService.currentUser()));
    }

    @PostMapping("/borrow/reject")
    @PreAuthorize("hasRole('HOSPITAL')")
    public Result<BorrowOrder> reject(@RequestBody BorrowActionRequest request) {
        return Result.success(borrowService.reject(request.getBorrowId(), request.getRemark(), currentUserService.currentUser()));
    }

    @PostMapping("/borrow/lend")
    @PreAuthorize("hasRole('HOSPITAL')")
    public Result<BorrowOrder> lend(@RequestBody BorrowActionRequest request) {
        return Result.success(borrowService.lend(request.getBorrowId(), request.getRemark(), currentUserService.currentUser()));
    }

    @PostMapping("/borrow/receive")
    @PreAuthorize("hasRole('HOSPITAL')")
    public Result<BorrowOrder> receive(@RequestBody BorrowActionRequest request) {
        return Result.success(borrowService.receive(request.getBorrowId(), request.getRemark(), currentUserService.currentUser()));
    }

    @PostMapping("/borrow/return/apply")
    @PreAuthorize("hasRole('HOSPITAL')")
    public Result<BorrowOrder> returnApply(@RequestBody BorrowActionRequest request) {
        return Result.success(borrowService.returnApply(request.getBorrowId(), request.getRemark(), currentUserService.currentUser()));
    }

    @PostMapping("/borrow/return/confirm")
    @PreAuthorize("hasRole('HOSPITAL')")
    public Result<BorrowOrder> returnConfirm(@RequestBody BorrowActionRequest request) {
        return Result.success(borrowService.returnConfirm(request.getBorrowId(), request.getRemark(), currentUserService.currentUser()));
    }

    @Data
    public static class BorrowActionRequest {
        private Long borrowId;
        private String deviceCode;
        private Long lenderHospitalId;
        private String reason;
        private LocalDate expectedReturnDate;
        private String remark;
    }
}
