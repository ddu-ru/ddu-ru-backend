package com.dduru.gildongmu.post.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

public record PublicPostListRequest(
        @Schema(description = "직전 페이지 마지막 게시글 ID. 첫 페이지에서는 생략")
        Long cursor,
        @Schema(description = "페이지 크기. 생략하거나 1~50 범위를 벗어나면 10으로 보정")
        Integer size
) {
    public PublicPostListRequest {
        if (size == null || size < 1 || size > 50) {
            size = 10;
        }
    }

    public static PublicPostListRequest firstPage() {
        return new PublicPostListRequest(null, null);
    }
}
