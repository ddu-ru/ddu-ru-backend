package com.dduru.gildongmu.admin.bgcolor.controller;

import com.dduru.gildongmu.admin.bgcolor.dto.AdminBgColorReorderRequest;
import com.dduru.gildongmu.admin.bgcolor.dto.AdminBgColorResponse;
import com.dduru.gildongmu.admin.bgcolor.dto.AdminBgColorUpdateRequest;
import com.dduru.gildongmu.admin.bgcolor.service.AdminBgColorService;
import com.dduru.gildongmu.common.annotation.CurrentUser;
import com.dduru.gildongmu.common.dto.ApiResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/bg-colors")
public class AdminBgColorController implements AdminBgColorApiDocs {

    private final AdminBgColorService service;

    @Override
    @GetMapping
    public ResponseEntity<ApiResult<List<AdminBgColorResponse>>> findAll() {
        return ResponseEntity.ok(ApiResult.ok(service.findAll()));
    }

    @Override
    @PatchMapping("/{bgColorId}")
    public ResponseEntity<ApiResult<AdminBgColorResponse>> update(
            @PathVariable Long bgColorId,
            @CurrentUser Long adminUserId,
            @Valid @RequestBody AdminBgColorUpdateRequest request
    ) {
        return ResponseEntity.ok(ApiResult.ok(service.update(bgColorId, adminUserId, request)));
    }

    @Override
    @PatchMapping("/display-orders")
    public ResponseEntity<ApiResult<List<AdminBgColorResponse>>> reorder(
            @CurrentUser Long adminUserId,
            @Valid @RequestBody AdminBgColorReorderRequest request
    ) {
        return ResponseEntity.ok(ApiResult.ok(service.reorder(adminUserId, request)));
    }
}
