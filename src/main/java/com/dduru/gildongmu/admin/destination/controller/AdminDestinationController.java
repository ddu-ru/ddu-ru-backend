package com.dduru.gildongmu.admin.destination.controller;

import com.dduru.gildongmu.admin.destination.dto.AdminDestinationListResponse;
import com.dduru.gildongmu.admin.destination.dto.AdminDestinationRequest;
import com.dduru.gildongmu.admin.destination.dto.AdminDestinationResponse;
import com.dduru.gildongmu.admin.destination.service.AdminDestinationService;
import com.dduru.gildongmu.common.annotation.CurrentUser;
import com.dduru.gildongmu.common.dto.ApiResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/destinations")
public class AdminDestinationController implements AdminDestinationApiDocs {

    private final AdminDestinationService service;

    @Override
    @GetMapping
    public ResponseEntity<ApiResult<AdminDestinationListResponse>> findAll(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean active,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResult.ok(service.findAll(keyword, active, pageable)));
    }

    @Override
    @PostMapping
    public ResponseEntity<ApiResult<AdminDestinationResponse>> create(
            @CurrentUser Long adminUserId,
            @Valid @RequestBody AdminDestinationRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResult.created(service.create(adminUserId, request)));
    }

    @Override
    @PatchMapping("/{destinationId}")
    public ResponseEntity<ApiResult<AdminDestinationResponse>> update(
            @PathVariable Long destinationId,
            @CurrentUser Long adminUserId,
            @Valid @RequestBody AdminDestinationRequest request
    ) {
        return ResponseEntity.ok(ApiResult.ok(service.update(destinationId, adminUserId, request)));
    }

    @Override
    @DeleteMapping("/{destinationId}")
    public ResponseEntity<ApiResult<Void>> deactivate(
            @PathVariable Long destinationId,
            @CurrentUser Long adminUserId
    ) {
        service.deactivate(destinationId, adminUserId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(ApiResult.noContent());
    }
}
