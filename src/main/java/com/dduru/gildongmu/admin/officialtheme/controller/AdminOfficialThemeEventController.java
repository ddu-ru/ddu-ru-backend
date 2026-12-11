package com.dduru.gildongmu.admin.officialtheme.controller;

import com.dduru.gildongmu.admin.officialtheme.dto.request.AdminOfficialThemeEventRequest;
import com.dduru.gildongmu.admin.officialtheme.dto.response.AdminOfficialThemeEventResponse;
import com.dduru.gildongmu.admin.officialtheme.service.AdminOfficialThemeEventService;
import com.dduru.gildongmu.common.annotation.CurrentUser;
import com.dduru.gildongmu.common.dto.ApiResult;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/official-theme-events")
public class AdminOfficialThemeEventController implements AdminOfficialThemeEventApiDocs {

    private final AdminOfficialThemeEventService service;

    @Override
    @PostMapping
    public ResponseEntity<ApiResult<AdminOfficialThemeEventResponse>> create(
            @CurrentUser Long adminId,
            @Validated({Default.class, AdminOfficialThemeEventRequest.Create.class})
            @RequestBody AdminOfficialThemeEventRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResult.created(service.create(adminId, request)));
    }

    @Override
    @PatchMapping("/{eventId}")
    public ResponseEntity<ApiResult<AdminOfficialThemeEventResponse>> update(
            @PathVariable Long eventId, @CurrentUser Long adminId, @Valid @RequestBody AdminOfficialThemeEventRequest request
    ) {
        return ResponseEntity.ok(ApiResult.ok(service.update(eventId, adminId, request)));
    }

    @Override
    @PostMapping("/{eventId}/publish")
    public ResponseEntity<ApiResult<AdminOfficialThemeEventResponse>> publish(
            @PathVariable Long eventId, @CurrentUser Long adminId
    ) {
        return ResponseEntity.ok(ApiResult.ok(service.publish(eventId, adminId)));
    }
}
