package com.dduru.gildongmu.officialtheme.repository;

import com.dduru.gildongmu.officialtheme.domain.OfficialThemeTicket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OfficialThemeTicketRepository extends JpaRepository<OfficialThemeTicket, Long> {

    Optional<OfficialThemeTicket> findByEventIdAndUserId(Long eventId, Long userId);

    List<OfficialThemeTicket> findAllByUserIdAndEventIdIn(Long userId, Collection<Long> eventIds);
}
