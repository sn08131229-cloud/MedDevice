package com.medical.device.controller;

import com.medical.device.common.Result;
import com.medical.device.config.SecurityLimitProperties;
import com.medical.device.entity.User;
import com.medical.device.security.ClientIpUtils;
import com.medical.device.security.SimpleRateLimiter;
import com.medical.device.service.AuditLogService;
import com.medical.device.service.CurrentUserService;
import com.medical.device.service.ai.AiFormFillRequest;
import com.medical.device.service.ai.AiFormFillResponse;
import com.medical.device.service.ai.AiFormFillService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.time.Duration;

@RestController
@RequiredArgsConstructor
public class AiController {

    private final AiFormFillService aiFormFillService;
    private final CurrentUserService currentUserService;
    private final SimpleRateLimiter rateLimiter;
    private final AuditLogService auditLogService;
    private final SecurityLimitProperties securityLimitProperties;

    @PostMapping("/ai/form-fill")
    public Result<AiFormFillResponse> formFill(
            @RequestBody @Validated AiFormFillRequest request,
            HttpServletRequest servletRequest
    ) {
        User user = currentUserService.currentUser();
        SecurityLimitProperties.Limit limit = securityLimitProperties.getAi();

        rateLimiter.check(
                buildAiLimiterKey(user, servletRequest),
                limit.getCapacity(),
                Duration.ofSeconds(limit.getWindowSeconds()),
                "AI 请求过于频繁，请稍后再试"
        );

        try {
            AiFormFillResponse response = aiFormFillService.fill(request, user);
            auditLogService.record(
                    "AI_FORM_FILL",
                    "AI",
                    response.getIntent(),
                    user,
                    servletRequest,
                    true,
                    "AI form fill success"
            );
            return Result.success(response);
        } catch (RuntimeException e) {
            auditLogService.record(
                    "AI_FORM_FILL",
                    "AI",
                    request.getPage(),
                    user,
                    servletRequest,
                    false,
                    e.getMessage()
            );
            throw e;
        }
    }

    private String buildAiLimiterKey(
            User user,
            HttpServletRequest servletRequest
    ) {
        return "ai:"
                + ClientIpUtils.getClientIp(servletRequest)
                + ":"
                + user.getId();
    }
}
