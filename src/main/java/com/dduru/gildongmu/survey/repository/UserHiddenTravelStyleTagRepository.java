package com.dduru.gildongmu.survey.repository;

import com.dduru.gildongmu.survey.domain.UserHiddenTravelStyleTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface UserHiddenTravelStyleTagRepository extends JpaRepository<UserHiddenTravelStyleTag, Long> {

    @Query("""
            select h.tag.name from UserHiddenTravelStyleTag h
            where h.user.id = :userId and h.tag.name in :names
            """)
    Set<String> findHiddenNames(@Param("userId") Long userId, @Param("names") List<String> names);

    Optional<UserHiddenTravelStyleTag> findByUserIdAndTagId(Long userId, Long tagId);
}
