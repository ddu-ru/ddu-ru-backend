package com.dduru.gildongmu.survey.controller;

import com.dduru.gildongmu.common.annotation.CurrentUser;
import com.dduru.gildongmu.common.dto.ApiResult;
import com.dduru.gildongmu.survey.dto.response.TravelStyleTagListResponse;
import com.dduru.gildongmu.survey.service.TravelStyleTagQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users/me/travel-style-tags")
public class TravelStyleTagController implements TravelStyleTagApiDocs {

    private final TravelStyleTagQueryService queryService;

    @Override
    @GetMapping
    public ResponseEntity<ApiResult<TravelStyleTagListResponse>> getMyTags(@CurrentUser Long userId) {
        return ResponseEntity.ok(ApiResult.ok(queryService.getMyTags(userId)));
    }
}
