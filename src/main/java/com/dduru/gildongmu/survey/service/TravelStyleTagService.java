package com.dduru.gildongmu.survey.service;

import com.dduru.gildongmu.profile.repository.ProfileRepository;
import com.dduru.gildongmu.survey.domain.AvatarProfile;
import com.dduru.gildongmu.survey.domain.TravelStyleTag;
import com.dduru.gildongmu.survey.domain.UserHiddenTravelStyleTag;
import com.dduru.gildongmu.survey.dto.request.TravelStyleTagVisibilityRequest;
import com.dduru.gildongmu.survey.dto.response.TravelStyleTagResponse;
import com.dduru.gildongmu.survey.exception.TravelStyleTagNotFoundException;
import com.dduru.gildongmu.survey.repository.TravelStyleTagRepository;
import com.dduru.gildongmu.survey.repository.UserHiddenTravelStyleTagRepository;
import com.dduru.gildongmu.user.domain.User;
import com.dduru.gildongmu.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TravelStyleTagService {

    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final TravelStyleTagRepository tagRepository;
    private final UserHiddenTravelStyleTagRepository hiddenRepository;
    private final TravelStyleTagQueryService queryService;

    @Transactional
    public TravelStyleTagResponse updateVisibility(Long userId, Long tagId, TravelStyleTagVisibilityRequest request) {
        // 숨김 행이 아직 없는 경우에도 같은 사용자의 공개 설정 변경을 직렬화한다.
        User user = userRepository.getByIdWithLockOrThrow(userId);
        AvatarProfile avatar = profileRepository.getByUserIdOrThrow(userId).getAvatar();
        TravelStyleTag tag = tagRepository.findById(tagId)
                .filter(candidate -> queryService.namesOf(avatar).contains(candidate.getName()))
                .orElseThrow(TravelStyleTagNotFoundException::new);

        var hidden = hiddenRepository.findByUserIdAndTagId(userId, tagId);
        if (request.isVisible()) {
            hidden.ifPresent(hiddenRepository::delete);
        } else if (hidden.isEmpty()) {
            hiddenRepository.save(UserHiddenTravelStyleTag.hide(user, tag));
        }
        return new TravelStyleTagResponse(tagId, tag.getName(), request.isVisible());
    }
}
