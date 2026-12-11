package com.dduru.gildongmu.officialtheme.controller;

import com.dduru.gildongmu.common.annotation.CurrentUser;
import com.dduru.gildongmu.common.annotation.OptionalCurrentUser;
import com.dduru.gildongmu.common.dto.ApiResult;
import com.dduru.gildongmu.officialtheme.dto.request.CancelOfficialThemeTicketRequest;
import com.dduru.gildongmu.officialtheme.dto.request.ClaimOfficialThemeTicketRequest;
import com.dduru.gildongmu.officialtheme.dto.request.OfficialThemePageRequest;
import com.dduru.gildongmu.officialtheme.dto.response.OfficialThemeBannerResponse;
import com.dduru.gildongmu.officialtheme.dto.response.OfficialThemeEventDetail;
import com.dduru.gildongmu.officialtheme.dto.response.OfficialThemeEventPage;
import com.dduru.gildongmu.officialtheme.dto.response.OfficialThemeTicketResponse;
import com.dduru.gildongmu.officialtheme.service.OfficialThemeQueryService;
import com.dduru.gildongmu.officialtheme.service.OfficialThemeTicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(OfficialThemeEventController.BASE_PATH)
public class OfficialThemeEventController implements OfficialThemeEventApiDocs {

    public static final String BASE_PATH = "/api/v1/official-theme-events";

    private final OfficialThemeQueryService queryService;
    private final OfficialThemeTicketService ticketService;

    @Override
    @GetMapping("/banner")
    public ResponseEntity<ApiResult<OfficialThemeBannerResponse>> banner() {
        return ResponseEntity.ok(ApiResult.ok(queryService.banner()));
    }

    @Override
    @GetMapping
    public ResponseEntity<ApiResult<OfficialThemeEventPage>> list(
            @Valid @ModelAttribute OfficialThemePageRequest request, @OptionalCurrentUser Long userId
    ) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(ApiResult.ok(queryService.list(request.page(), userId)));
    }

    @Override
    @GetMapping("/{eventId}")
    public ResponseEntity<ApiResult<OfficialThemeEventDetail>> detail(
            @PathVariable Long eventId, @OptionalCurrentUser Long userId
    ) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(ApiResult.ok(queryService.detail(eventId, userId)));
    }

    @Override
    @PutMapping("/{eventId}/my-ticket")
    public ResponseEntity<ApiResult<OfficialThemeTicketResponse>> claim(
            @PathVariable Long eventId, @CurrentUser Long userId,
            @Valid @RequestBody ClaimOfficialThemeTicketRequest request
    ) {
        var result = ticketService.claim(eventId, userId, request.expectedVersion());
        if (result.issued()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(ApiResult.created(result.ticket()));
        }
        return ResponseEntity.ok(ApiResult.ok(result.ticket()));
    }

    @Override
    @DeleteMapping("/{eventId}/my-ticket")
    public ResponseEntity<ApiResult<Void>> cancel(
            @PathVariable Long eventId, @CurrentUser Long userId,
            @Valid @ModelAttribute CancelOfficialThemeTicketRequest request
    ) {
        ticketService.cancel(eventId, userId, request.version());
        return ResponseEntity.noContent().build();
    }
}
