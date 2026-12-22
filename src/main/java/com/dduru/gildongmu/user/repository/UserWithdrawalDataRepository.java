package com.dduru.gildongmu.user.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class UserWithdrawalDataRepository {

    private final JdbcTemplate jdbcTemplate;

    public void deletePrivateData(Long userId) {
        jdbcTemplate.update("DELETE FROM user_hidden_travel_style_tags WHERE user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM survey_activity_tags WHERE survey_id IN (SELECT id FROM surveys WHERE user_id = ?)", userId);
        jdbcTemplate.update("DELETE FROM surveys WHERE user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM travel_tendencies WHERE user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM user_onboardings WHERE user_id = ?", userId);

        jdbcTemplate.update("DELETE FROM mate_recommendations WHERE batch_id IN (SELECT id FROM mate_recommendation_batches WHERE user_id = ?)", userId);
        jdbcTemplate.update("DELETE FROM mate_recommendation_batches WHERE user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM mate_recommendation_passes WHERE user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM user_recommendation_available_dates WHERE user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM user_recommendation_destination_preferences WHERE user_id = ?", userId);

        List<RemovedLikeCount> removedLikes = jdbcTemplate.query("""
                        SELECT post_id, COUNT(*) AS removed_count
                        FROM post_likes
                        WHERE user_id = ?
                        GROUP BY post_id
                        """,
                (resultSet, rowNum) -> new RemovedLikeCount(
                        resultSet.getLong("post_id"),
                        resultSet.getInt("removed_count")
                ),
                userId
        );
        removedLikes.forEach(like -> jdbcTemplate.update("""
                        UPDATE posts
                        SET like_count = CASE
                            WHEN like_count >= ? THEN like_count - ?
                            ELSE 0
                        END
                        WHERE id = ?
                        """,
                like.count(), like.count(), like.postId()));
        jdbcTemplate.update("DELETE FROM post_likes WHERE user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM notifications WHERE recipient_user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM user_fcm_tokens WHERE user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM user_blocks WHERE blocker_user_id = ? OR blocked_user_id = ?", userId, userId);
        jdbcTemplate.update("DELETE FROM super_host_exposures WHERE user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM super_host_tickets WHERE user_id = ?", userId);
    }

    private record RemovedLikeCount(Long postId, int count) {
    }
}
