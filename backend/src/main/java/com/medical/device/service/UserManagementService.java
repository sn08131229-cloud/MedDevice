package com.medical.device.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.medical.device.common.BizException;
import com.medical.device.entity.FlowRecord;
import com.medical.device.entity.Organization;
import com.medical.device.entity.User;
import com.medical.device.mapper.FlowRecordMapper;
import com.medical.device.mapper.OrganizationMapper;
import com.medical.device.mapper.UserMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserManagementService {

    private static final Set<String> ROLES = Set.of(
            "ADMIN",
            "SUPPLIER",
            "HOSPITAL",
            "REGULATOR"
    );

    private final UserMapper userMapper;
    private final FlowRecordMapper flowRecordMapper;
    private final OrganizationMapper organizationMapper;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;
    private final AuditLogService auditLogService;

    public List<UserView> listUsers(String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            String trimmedKeyword = keyword.trim();
            wrapper.and(item -> item
                    .like(User::getUsername, trimmedKeyword)
                    .or()
                    .like(User::getRealName, trimmedKeyword)
                    .or()
                    .like(User::getOrgName, trimmedKeyword));
        }

        wrapper.orderByAsc(User::getRole)
                .orderByAsc(User::getOrgId)
                .orderByAsc(User::getId);

        return userMapper.selectList(wrapper)
                .stream()
                .map(this::toView)
                .collect(Collectors.toList());
    }

    public List<LoginAccountView> listLoginAccounts() {
        return userMapper.selectList(
                        new LambdaQueryWrapper<User>()
                                .eq(User::getStatus, 1)
                                .orderByAsc(User::getRole)
                                .orderByAsc(User::getOrgId)
                                .orderByAsc(User::getId)
                )
                .stream()
                .map(user -> {
                    LoginAccountView view = new LoginAccountView();
                    view.setUsername(user.getUsername());
                    view.setRealName(user.getRealName());
                    view.setRole(user.getRole());
                    view.setOrgName(user.getOrgName());
                    return view;
                })
                .collect(Collectors.toList());
    }

    public UserView createUser(
            CreateUserCommand command,
            HttpServletRequest request
    ) {
        User operator = currentUserService.currentUser();

        String username = normalize(command.getUsername());
        String password = command.getPassword();
        String role = normalize(command.getRole()).toUpperCase();

        if (!StringUtils.hasText(username)) {
            throw new BizException("用户名不能为空");
        }
        if (!StringUtils.hasText(password)) {
            throw new BizException("密码不能为空");
        }
        if (!ROLES.contains(role)) {
            throw new BizException("角色不合法");
        }
        if (command.getOrgId() == null) {
            throw new BizException("请选择机构");
        }
        if (existsUsername(username)) {
            throw new BizException("用户名已存在");
        }

        Organization organization = organizationMapper.selectById(command.getOrgId());
        if (organization == null) {
            throw new BizException("机构不存在");
        }
        if (!role.equalsIgnoreCase(organization.getOrgType())) {
            throw new BizException("用户角色必须与机构类型一致");
        }

        LocalDateTime now = LocalDateTime.now();
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRealName(resolveRealName(command.getRealName(), username));
        user.setRole(role);
        user.setOrgId(organization.getOrgId());
        user.setOrgName(organization.getOrgName());
        user.setStatus(1);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        userMapper.insert(user);

        auditLogService.record(
                "USER_CREATE",
                "USER",
                user.getUsername(),
                operator,
                request,
                true,
                "Create user " + user.getUsername()
        );

        return toView(user);
    }

    public UserView updateStatus(
            Long userId,
            Integer status,
            HttpServletRequest request
    ) {
        User operator = currentUserService.currentUser();
        User target = getRequiredUser(userId);
        int normalizedStatus = status == null || status != 1 ? 0 : 1;

        if (operator.getId().equals(target.getId())) {
            throw new BizException("不能停用当前登录账号");
        }
        if (target.getRole().equals("ADMIN")
                && normalizedStatus == 0
                && activeAdminCountExcluding(target.getId()) == 0) {
            throw new BizException("至少需要保留一个可用管理员账号");
        }

        target.setStatus(normalizedStatus);
        target.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(target);

        auditLogService.record(
                normalizedStatus == 1 ? "USER_ENABLE" : "USER_DISABLE",
                "USER",
                target.getUsername(),
                operator,
                request,
                true,
                "Change user status to " + normalizedStatus
        );

        return toView(target);
    }

    public void deleteUser(
            Long userId,
            HttpServletRequest request
    ) {
        User operator = currentUserService.currentUser();
        User target = getRequiredUser(userId);

        if (operator.getId().equals(target.getId())) {
            throw new BizException("不能删除当前登录账号");
        }
        if (target.getRole().equals("ADMIN")
                && activeAdminCountExcluding(target.getId()) == 0) {
            throw new BizException("至少需要保留一个管理员账号");
        }

        Long flowCount = flowRecordMapper.selectCount(
                new LambdaQueryWrapper<FlowRecord>()
                        .eq(FlowRecord::getOperator, target.getUsername())
        );
        if (flowCount != null && flowCount > 0) {
            throw new BizException("该用户已有流转记录，不能物理删除，请改为停用账号");
        }

        userMapper.deleteById(target.getId());

        auditLogService.record(
                "USER_DELETE",
                "USER",
                target.getUsername(),
                operator,
                request,
                true,
                "Delete user " + target.getUsername()
        );
    }

    private User getRequiredUser(Long userId) {
        if (userId == null) {
            throw new BizException("用户ID不能为空");
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }

        return user;
    }

    private boolean existsUsername(String username) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username)
        );
        return count != null && count > 0;
    }

    private long activeAdminCountExcluding(Long userId) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .eq(User::getRole, "ADMIN")
                        .eq(User::getStatus, 1)
                        .ne(User::getId, userId)
        );
        return count == null ? 0 : count;
    }

    private String normalize(String value) {
        return StringUtils.hasText(value) ? value.trim() : "";
    }

    private String resolveRealName(
            String realName,
            String username
    ) {
        return StringUtils.hasText(realName) ? realName.trim() : username;
    }

    private UserView toView(User user) {
        UserView view = new UserView();
        view.setId(user.getId());
        view.setUsername(user.getUsername());
        view.setRealName(user.getRealName());
        view.setRole(user.getRole());
        view.setOrgId(user.getOrgId());
        view.setOrgName(user.getOrgName());
        view.setStatus(user.getStatus());
        view.setCreatedAt(user.getCreatedAt());
        view.setUpdatedAt(user.getUpdatedAt());
        return view;
    }

    @Data
    public static class CreateUserCommand {
        private String username;
        private String password;
        private String realName;
        private String role;
        private Long orgId;
    }

    @Data
    public static class StatusCommand {
        private Integer status;
    }

    @Data
    public static class UserView {
        private Long id;
        private String username;
        private String realName;
        private String role;
        private Long orgId;
        private String orgName;
        private Integer status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data
    public static class LoginAccountView {
        private String username;
        private String realName;
        private String role;
        private String orgName;
    }
}
