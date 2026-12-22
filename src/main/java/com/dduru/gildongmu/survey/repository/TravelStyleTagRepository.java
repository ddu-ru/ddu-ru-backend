package com.dduru.gildongmu.survey.repository;

import com.dduru.gildongmu.survey.domain.TravelStyleTag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TravelStyleTagRepository extends JpaRepository<TravelStyleTag, Long> {

    List<TravelStyleTag> findByNameIn(List<String> names);
}
