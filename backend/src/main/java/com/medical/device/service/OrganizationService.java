package com.medical.device.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.medical.device.common.BizException;
import com.medical.device.entity.Organization;
import com.medical.device.mapper.OrganizationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrganizationService {

    private final OrganizationMapper organizationMapper;

    public List<Organization> list(String orgType) {
        LambdaQueryWrapper<Organization> wrapper = new LambdaQueryWrapper<>();
        if (orgType != null && !orgType.isBlank()) {
            wrapper.eq(Organization::getOrgType, orgType);
        }
        wrapper.orderByAsc(Organization::getOrgId);
        return organizationMapper.selectList(wrapper);
    }

    public Organization getRequired(Long orgId) {
        Organization organization = organizationMapper.selectById(orgId);
        if (organization == null) {
            throw new BizException("机构不存在: " + orgId);
        }
        return organization;
    }
}
