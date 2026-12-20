package com.dduru.gildongmu.profile.controller;

import com.dduru.gildongmu.common.dto.ApiResult;
import com.dduru.gildongmu.profile.dto.response.PublicProfileResponse;
import com.dduru.gildongmu.profile.service.PublicProfileQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users/{userId}")
public class PublicProfileController implements PublicProfileApiDocs {

    private final PublicProfileQueryService service;

    @Override
    @GetMapping("/profile")
    public ResponseEntity<ApiResult<PublicProfileResponse>> retrieve(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResult.ok(service.retrieve(userId)));
    }
}
