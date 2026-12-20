package com.dduru.gildongmu.post.service;

import com.dduru.gildongmu.block.policy.UserBlockPolicy;
import com.dduru.gildongmu.like.repository.PostLikeRepository;
import com.dduru.gildongmu.post.domain.Post;
import com.dduru.gildongmu.post.domain.enums.MyPagePostFilter;
import com.dduru.gildongmu.post.domain.enums.MyPagePostSortType;
import com.dduru.gildongmu.post.dto.request.PublicPostListRequest;
import com.dduru.gildongmu.post.dto.response.PublicPostListResponse;
import com.dduru.gildongmu.post.dto.response.PublicPostSummaryResponse;
import com.dduru.gildongmu.post.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PublicPostQueryService {

    private final UserBlockPolicy blockPolicy;
    private final PostRepository postRepository;
    private final PostLikeRepository postLikeRepository;

    public PublicPostListResponse retrieve(Long viewerId, Long authorId, PublicPostListRequest request, LocalDate today) {
        if (blockPolicy.isBlockedBetween(viewerId, authorId)) {
            return PublicPostListResponse.of(0, List.of(), false);
        }

        List<Post> posts = postRepository.findPostsByUserId(
                authorId, MyPagePostFilter.ALL, request.cursor(),
                PageRequest.of(0, request.size() + 1), today, MyPagePostSortType.LATEST
        );
        boolean hasNext = posts.size() > request.size();
        List<Post> page = hasNext ? posts.subList(0, request.size()) : posts;
        Set<Long> likedIds = page.isEmpty() ? Set.of() : postLikeRepository.findLikedPostIdsByUserId(
                viewerId, page.stream().map(Post::getId).toList()
        );
        List<PublicPostSummaryResponse> summaries = page.stream()
                .map(post -> PublicPostSummaryResponse.from(post, today, likedIds.contains(post.getId())))
                .toList();
        return PublicPostListResponse.of(postRepository.countTotalPostsByUserId(authorId), summaries, hasNext);
    }
}
