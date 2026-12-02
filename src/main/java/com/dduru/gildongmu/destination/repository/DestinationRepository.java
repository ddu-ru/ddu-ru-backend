package com.dduru.gildongmu.destination.repository;

import com.dduru.gildongmu.destination.domain.Destination;
import com.dduru.gildongmu.destination.exception.DestinationNotFoundException;
import com.dduru.gildongmu.destination.exception.InactiveDestinationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface DestinationRepository extends JpaRepository<Destination, Long>, DestinationRepositoryCustom {

    List<Destination> findByCityIn(List<String> cities);

    List<Destination> findByCityInAndActiveTrue(List<String> cities);

    List<Destination> findByCountryCodeIn(Collection<String> countryCodes);

    List<Destination> findByCountryCodeInAndActiveTrue(Collection<String> countryCodes);

    List<Destination> findAllByIdInAndActiveTrue(Collection<Long> ids);

    boolean existsByCountryCodeIgnoreCaseAndCityIgnoreCase(String countryCode, String city);

    boolean existsByCountryCodeIgnoreCaseAndCityIgnoreCaseAndIdNot(String countryCode, String city, Long id);

    @Query("""
            SELECT d FROM Destination d
            WHERE (:keyword IS NULL OR LOWER(d.countryName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(d.city) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:active IS NULL OR d.active = :active)
            """)
    Page<Destination> searchForAdmin(@Param("keyword") String keyword, @Param("active") Boolean active, Pageable pageable);

    @Query(value = "SELECT p.destination_id FROM posts p JOIN destinations d ON d.id = p.destination_id " +
            "WHERE p.created_at >= :since AND p.is_deleted = false " +
            "AND d.is_active = true " +
            "GROUP BY p.destination_id " +
            "ORDER BY (COUNT(*) + COALESCE(SUM(p.view_count), 0) + COALESCE(SUM(p.like_count), 0)) DESC " +
            "LIMIT 10", nativeQuery = true)
    List<Long> findPopularDestinationIds(@Param("since") LocalDateTime since);

    default Destination getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(DestinationNotFoundException::new);
    }

    default Destination getActiveByIdOrThrow(Long id) {
        Destination destination = getByIdOrThrow(id);
        if (!destination.isActive()) {
            throw new InactiveDestinationException();
        }
        return destination;
    }
}
