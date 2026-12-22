package com.dduru.gildongmu.post.dto.response;

import com.dduru.gildongmu.post.domain.Post;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

public record PublicPostSummaryResponse(
        Long id,
        String title,
        String destination,
        LocalDate startDate,
        LocalDate endDate,
        int recruitCount,
        int recruitCapacity,
        @Schema(nullable = true)
        String photoUrl,
        MyPagePostDisplayStatus displayStatus,
        int viewCount,
        int likeCount,
        @Schema(description = "조회자의 좋아요 여부")
        boolean isLiked
) {
    public static PublicPostSummaryResponse from(Post post, LocalDate today, boolean isLiked) {
        return new PublicPostSummaryResponse(
                post.getId(), post.getTitle(), post.getDestination().getCity(),
                post.getStartDate(), post.getEndDate(), post.getRecruitCount(), post.getRecruitCapacity(),
                post.getPhotoUrl(), MyPagePostDisplayStatus.from(post, today),
                post.getViewCount(), post.getLikeCount(), isLiked
        );
    }
}
