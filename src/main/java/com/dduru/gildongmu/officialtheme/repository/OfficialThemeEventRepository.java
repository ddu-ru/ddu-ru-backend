package com.dduru.gildongmu.officialtheme.repository;

import com.dduru.gildongmu.officialtheme.domain.OfficialThemeEvent;
import com.dduru.gildongmu.officialtheme.domain.OfficialThemeEvent.PublicationStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface OfficialThemeEventRepository extends JpaRepository<OfficialThemeEvent, Long> {

    @EntityGraph(attributePaths = "destination")
    Page<OfficialThemeEvent> findByPublicationStatus(PublicationStatus publicationStatus, Pageable pageable);

    @EntityGraph(attributePaths = "destination")
    Optional<OfficialThemeEvent> findByIdAndPublicationStatus(Long id, PublicationStatus publicationStatus);

    @Query("""
            SELECT e.details.imageUrl FROM OfficialThemeEvent e
            WHERE e.publicationStatus = :status AND e.details.applicationClosesAt > :now
            ORDER BY e.details.applicationOpensAt DESC, e.id DESC
            """)
    Optional<String> findBannerImage(@Param("status") PublicationStatus status, @Param("now") LocalDateTime now,
                                     Limit limit);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM OfficialThemeEvent e WHERE e.id = :id")
    Optional<OfficialThemeEvent> findByIdForUpdate(@Param("id") Long id);
}
