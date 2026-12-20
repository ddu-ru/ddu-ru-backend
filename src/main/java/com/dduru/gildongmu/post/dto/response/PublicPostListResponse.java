package com.dduru.gildongmu.post.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record PublicPostListResponse(
        @Schema(description = "조회 가능한 전체 작성글 수")
        long totalPostCount,
        List<PublicPostSummaryResponse> posts,
        @Schema(description = "다음 페이지가 없으면 null", nullable = true)
        Long nextCursor,
        boolean hasNext,
        @Schema(description = "현재 페이지의 글 수")
        int size
) {
    public static PublicPostListResponse of(long total, List<PublicPostSummaryResponse> posts, boolean hasNext) {
        Long cursor = hasNext ? posts.get(posts.size() - 1).id() : null;
        return new PublicPostListResponse(total, posts, cursor, hasNext, posts.size());
    }
}
