package com.dduru.gildongmu.profile.repository;

import com.dduru.gildongmu.profile.domain.BgColor;
import com.dduru.gildongmu.profile.exception.BgColorNotFoundException;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BgColorRepository extends JpaRepository<BgColor, Long> {

    List<BgColor> findAllByOrderByDisplayOrderAsc();

    boolean existsByHexCodeIgnoreCaseAndIdNot(String hexCode, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM BgColor b ORDER BY b.displayOrder ASC")
    List<BgColor> findAllForUpdate();

    default BgColor getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(BgColorNotFoundException::new);
    }
}
