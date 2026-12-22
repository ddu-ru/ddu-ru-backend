package com.dduru.gildongmu.survey.support;

import com.dduru.gildongmu.common.util.JsonConverter;
import com.dduru.gildongmu.survey.repository.AvatarProfileRepository;
import com.dduru.gildongmu.survey.repository.TravelStyleTagRegistrationRepository;
import com.dduru.gildongmu.survey.repository.TravelStyleTagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

import static com.dduru.gildongmu.survey.domain.TravelStyleTag.orderedNames;

// dev는 Flyway를 실행하지 않아 Hibernate가 만든 테이블에 기존 태그가 없다.
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DevTravelStyleTagInitializer implements ApplicationRunner {

    private final AvatarProfileRepository avatars;
    private final TravelStyleTagRepository tags;
    private final TravelStyleTagRegistrationRepository registration;
    private final JsonConverter jsonConverter;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<String> names = orderedNames(avatars.findAll().stream()
                .flatMap(avatar -> jsonConverter.convertJsonToList(avatar.getTags()).stream())
                .toList());
        if (names.isEmpty()) {
            return;
        }
        var existing = tags.findByNameIn(names).stream().map(tag -> tag.getName()).collect(Collectors.toSet());
        List<String> missing = names.stream().filter(name -> !existing.contains(name)).toList();
        if (!missing.isEmpty()) {
            registration.registerNames(missing);
        }
    }
}
