package com.medical.device.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.medical.device.common.BizException;
import com.medical.device.entity.User;
import com.medical.device.mapper.UserMapper;
import com.medical.device.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserMapper userMapper;
    private final AuditLogService auditLogService;

    public Map<String, Object> login(
            String username,
            String password,
            HttpServletRequest request
    ) {
        String normalizedUsername = normalizeUsername(username);

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            normalizedUsername,
                            password
                    )
            );
        } catch (AuthenticationException e) {
            auditLogService.recordAnonymous(
                    "LOGIN",
                    normalizedUsername,
                    request,
                    false,
                    "Bad credentials"
            );
            throw new BizException(401, "账号或密码错误");
        }

        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, normalizedUsername)
        );
        if (user == null) {
            auditLogService.recordAnonymous(
                    "LOGIN",
                    normalizedUsername,
                    request,
                    false,
                    "User not found after authentication"
            );
            throw new BizException(401, "账号或密码错误");
        }

        String token = jwtTokenProvider.generateToken(user);
        Map<String, Object> result = new LinkedHashMap<>();

        result.put("token", token);
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("role", user.getRole());
        result.put("orgId", user.getOrgId());
        result.put("orgName", user.getOrgName());

        auditLogService.record(
                "LOGIN",
                "AUTH",
                user.getUsername(),
                user,
                request,
                true,
                "Login success"
        );

        return result;
    }

    private String normalizeUsername(String username) {
        return StringUtils.hasText(username) ? username.trim() : "";
    }
}
