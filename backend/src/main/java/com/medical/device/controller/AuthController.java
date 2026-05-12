package com.medical.device.controller;

import com.medical.device.common.Result;
import com.medical.device.config.SecurityLimitProperties;
import com.medical.device.security.ClientIpUtils;
import com.medical.device.security.SimpleRateLimiter;
import com.medical.device.service.AuthService;
import com.medical.device.service.UserManagementService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotBlank;
import java.util.List;
import java.time.Duration;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserManagementService userManagementService;
    private final SimpleRateLimiter rateLimiter;
    private final SecurityLimitProperties securityLimitProperties;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(
            @RequestBody @Validated LoginRequest request,
            HttpServletRequest servletRequest
    ) {
        SecurityLimitProperties.Limit limit = securityLimitProperties.getLogin();
        String limiterKey = buildLoginLimiterKey(
                request.getUsername(),
                servletRequest
        );

        rateLimiter.check(
                limiterKey,
                limit.getCapacity(),
                Duration.ofSeconds(limit.getWindowSeconds()),
                "登录尝试过于频繁，请稍后再试"
        );

        return Result.success(
                authService.login(
                        request.getUsername(),
                        request.getPassword(),
                        servletRequest
                )
        );
    }

    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("ok");
    }

    @GetMapping("/login/accounts")
    public Result<List<UserManagementService.LoginAccountView>> loginAccounts() {
        return Result.success(userManagementService.listLoginAccounts());
    }

    @Data
    public static class LoginRequest {
        @NotBlank(message = "用户名不能为空")
        private String username;
        @NotBlank(message = "密码不能为空")
        private String password;
    }

    private String buildLoginLimiterKey(
            String username,
            HttpServletRequest servletRequest
    ) {
        return "login:"
                + ClientIpUtils.getClientIp(servletRequest)
                + ":"
                + (username == null ? "" : username.trim().toLowerCase());
    }
}
