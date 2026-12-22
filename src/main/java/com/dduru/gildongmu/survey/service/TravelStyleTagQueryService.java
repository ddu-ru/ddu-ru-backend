package com.dduru.gildongmu.survey.service;

import com.dduru.gildongmu.common.util.JsonConverter;
import com.dduru.gildongmu.profile.repository.ProfileRepository;
import com.dduru.gildongmu.survey.domain.AvatarProfile;
import com.dduru.gildongmu.survey.domain.TravelStyleTag;
import com.dduru.gildongmu.survey.dto.response.TravelStyleTagListResponse;
import com.dduru.gildongmu.survey.dto.response.TravelStyleTagResponse;
import com.dduru.gildongmu.survey.repository.TravelStyleTagRepository;
import com.dduru.gildongmu.survey.repository.UserHiddenTravelStyleTagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TravelStyleTagQueryService {

    private final ProfileRepository profileRepository;
    private final TravelStyleTagRepository tagRepository;
    private final UserHiddenTravelStyleTagRepository hiddenRepository;
    private final JsonConverter jsonConverter;

    public TravelStyleTagListResponse getMyTags(Long userId) {
        AvatarProfile avatar = profileRepository.getByUserIdOrThrow(userId).getAvatar();
        return new TravelStyleTagListResponse(currentTags(userId, avatar));
    }

    public List<String> getVisibleNames(Long userId, AvatarProfile avatar) {
        return currentTags(userId, avatar).stream()
                .filter(TravelStyleTagResponse::isVisible)
                .map(TravelStyleTagResponse::name)
                .toList();
    }

    List<String> namesOf(AvatarProfile avatar) {
        return avatar == null ? List.of() : TravelStyleTag.orderedNames(jsonConverter.convertJsonToList(avatar.getTags()));
    }

    private List<TravelStyleTagResponse> currentTags(Long userId, AvatarProfile avatar) {
        List<String> names = namesOf(avatar);
        if (names.isEmpty()) {
            return List.of();
        }
        Map<String, Long> ids = tagRepository.findByNameIn(names).stream()
                .collect(Collectors.toMap(TravelStyleTag::getName, TravelStyleTag::getId));
        Set<String> hidden = hiddenRepository.findHiddenNames(userId, names);
        return names.stream()
                .filter(ids::containsKey)
                .map(name -> new TravelStyleTagResponse(ids.get(name), name, !hidden.contains(name)))
                .toList();
    }
}
