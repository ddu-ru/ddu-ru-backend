package com.dduru.gildongmu.profile.controller;

import com.dduru.gildongmu.common.annotation.CurrentUser;
import com.dduru.gildongmu.common.dto.ApiResult;
import com.dduru.gildongmu.post.dto.request.PublicPostListRequest;
import com.dduru.gildongmu.post.dto.response.PublicPostListResponse;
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
    public ResponseEntity<ApiResult<PublicProfileResponse>> retrieve(
            @CurrentUser Long viewerId,
            @PathVariable Long userId
    ) {
        return ResponseEntity.ok(ApiResult.ok(service.retrieve(viewerId, userId)));
    }

    @Override
    @GetMapping("/posts")
    public ResponseEntity<ApiResult<PublicPostListResponse>> retrievePosts(
            @CurrentUser Long viewerId,
            @PathVariable Long userId,
            PublicPostListRequest request
    ) {
        return ResponseEntity.ok(ApiResult.ok(service.retrievePosts(viewerId, userId, request)));
    }
}
