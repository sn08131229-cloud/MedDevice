package com.medical.device.controller;

import com.medical.device.common.Result;
import com.medical.device.entity.Organization;
import com.medical.device.service.OrganizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class OrganizationController {

    private final OrganizationService organizationService;

    @GetMapping("/organizations")
    public Result<List<Organization>> list(@RequestParam(required = false) String orgType) {
        return Result.success(organizationService.list(orgType));
    }
}
