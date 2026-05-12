package com.medical.device.controller;

import com.medical.device.common.Result;
import com.medical.device.service.UserManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserManagementService userManagementService;

    @GetMapping("/users")
    public Result<List<UserManagementService.UserView>> list(
            @RequestParam(required = false) String keyword
    ) {
        return Result.success(userManagementService.listUsers(keyword));
    }

    @PostMapping("/users")
    public Result<UserManagementService.UserView> create(
            @RequestBody UserManagementService.CreateUserCommand command,
            HttpServletRequest request
    ) {
        return Result.success(
                userManagementService.createUser(command, request)
        );
    }

    @PatchMapping("/users/{userId}/status")
    public Result<UserManagementService.UserView> updateStatus(
            @PathVariable Long userId,
            @RequestBody UserManagementService.StatusCommand command,
            HttpServletRequest request
    ) {
        return Result.success(
                userManagementService.updateStatus(
                        userId,
                        command.getStatus(),
                        request
                )
        );
    }

    @DeleteMapping("/users/{userId}")
    public Result<Void> delete(
            @PathVariable Long userId,
            HttpServletRequest request
    ) {
        userManagementService.deleteUser(userId, request);
        return Result.success(null);
    }
}
