package com.dduru.gildongmu.survey.repository;

import com.dduru.gildongmu.survey.domain.TravelStyleTag;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class TravelStyleTagRegistrationRepository {

    private final JdbcTemplate jdbcTemplate;

    public void registerNames(List<String> names) {
        // 여러 아바타에서 같은 이름을 동시에 등록해도 기존 ID와 숨김 설정을 유지한다.
        List<String> ordered = TravelStyleTag.orderedNames(names).stream().sorted().toList();
        jdbcTemplate.batchUpdate("""
                INSERT INTO travel_style_tags (name, created_at, modified_at)
                VALUES (?, NOW(6), NOW(6))
                ON DUPLICATE KEY UPDATE id = id
                """, ordered, ordered.size(), (statement, name) -> statement.setString(1, name));
    }
}
