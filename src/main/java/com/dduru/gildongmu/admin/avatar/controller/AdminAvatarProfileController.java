package com.dduru.gildongmu.admin.avatar.controller;

import com.dduru.gildongmu.admin.avatar.dto.AdminAvatarProfileResponse;
import com.dduru.gildongmu.admin.avatar.dto.AdminAvatarProfileUpdateRequest;
import com.dduru.gildongmu.admin.avatar.service.AdminAvatarProfileService;
import com.dduru.gildongmu.common.annotation.CurrentUser;
import com.dduru.gildongmu.common.dto.ApiResult;
import com.dduru.gildongmu.survey.domain.enums.AvatarType;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/avatar-profiles")
public class AdminAvatarProfileController implements AdminAvatarProfileApiDocs {

    private final AdminAvatarProfileService service;

    @Override
    @GetMapping
    public ResponseEntity<ApiResult<List<AdminAvatarProfileResponse>>> findAll() {
        return ResponseEntity.ok(ApiResult.ok(service.findAll()));
    }

    @Override
    @GetMapping("/{avatarType}")
    public ResponseEntity<ApiResult<AdminAvatarProfileResponse>> findByType(@PathVariable AvatarType avatarType) {
        return ResponseEntity.ok(ApiResult.ok(service.findByType(avatarType)));
    }

    @Override
    @PatchMapping("/{avatarType}")
    public ResponseEntity<ApiResult<AdminAvatarProfileResponse>> update(
            @PathVariable AvatarType avatarType,
            @CurrentUser Long adminUserId,
            @Valid @RequestBody AdminAvatarProfileUpdateRequest request
    ) {
        return ResponseEntity.ok(ApiResult.ok(service.update(avatarType, adminUserId, request)));
    }
}
