package com.dduru.gildongmu.survey.controller;

import com.dduru.gildongmu.common.annotation.CurrentUser;
import com.dduru.gildongmu.common.dto.ApiResult;
import com.dduru.gildongmu.survey.dto.request.TravelStyleTagVisibilityRequest;
import com.dduru.gildongmu.survey.dto.response.TravelStyleTagListResponse;
import com.dduru.gildongmu.survey.dto.response.TravelStyleTagResponse;
import com.dduru.gildongmu.survey.service.TravelStyleTagQueryService;
import com.dduru.gildongmu.survey.service.TravelStyleTagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users/me/travel-style-tags")
public class TravelStyleTagController implements TravelStyleTagApiDocs {

    private final TravelStyleTagQueryService queryService;
    private final TravelStyleTagService tagService;

    @Override
    @GetMapping
    public ResponseEntity<ApiResult<TravelStyleTagListResponse>> getMyTags(@CurrentUser Long userId) {
        return ResponseEntity.ok(ApiResult.ok(queryService.getMyTags(userId)));
    }

    @Override
    @PatchMapping("/{tagId}")
    public ResponseEntity<ApiResult<TravelStyleTagResponse>> updateVisibility(
            @CurrentUser Long userId,
            @PathVariable Long tagId,
            @Valid @RequestBody TravelStyleTagVisibilityRequest request
    ) {
        return ResponseEntity.ok(ApiResult.ok(tagService.updateVisibility(userId, tagId, request)));
    }
}
