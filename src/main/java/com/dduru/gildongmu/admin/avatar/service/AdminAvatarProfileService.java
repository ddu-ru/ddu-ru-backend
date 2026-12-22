package com.dduru.gildongmu.admin.avatar.service;

import com.dduru.gildongmu.admin.audit.service.AdminAuditService;
import com.dduru.gildongmu.admin.avatar.dto.AdminAvatarProfileResponse;
import com.dduru.gildongmu.admin.avatar.dto.AdminAvatarProfileUpdateRequest;
import com.dduru.gildongmu.common.util.JsonConverter;
import com.dduru.gildongmu.common.validation.S3ImageUrlValidator;
import com.dduru.gildongmu.s3.enums.S3ImageDirectory;
import com.dduru.gildongmu.survey.domain.AvatarProfile;
import com.dduru.gildongmu.survey.domain.enums.AvatarType;
import com.dduru.gildongmu.survey.repository.AvatarProfileRepository;
import com.dduru.gildongmu.survey.repository.TravelStyleTagRegistrationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminAvatarProfileService {

    private final AvatarProfileRepository repository;
    private final JsonConverter jsonConverter;
    private final TravelStyleTagRegistrationRepository tagRegistrationRepository;
    private final AdminAuditService auditService;
    private final S3ImageUrlValidator imageUrlValidator;

    public List<AdminAvatarProfileResponse> findAll() {
        return repository.findAll().stream()
                .sorted(Comparator.comparingInt(profile -> profile.getAvatarType().getCode()))
                .map(profile -> AdminAvatarProfileResponse.from(profile, jsonConverter))
                .toList();
    }

    public AdminAvatarProfileResponse findByType(AvatarType avatarType) {
        return AdminAvatarProfileResponse.from(repository.getByAvatarTypeOrThrow(avatarType), jsonConverter);
    }

    @Transactional
    @CacheEvict(value = "avatarProfiles", key = "#avatarType.name()")
    public AdminAvatarProfileResponse update(AvatarType avatarType, Long adminUserId,
                                             AdminAvatarProfileUpdateRequest request) {
        AvatarProfile profile = repository.getByAvatarTypeOrThrow(avatarType);
        AdminAvatarProfileResponse before = AdminAvatarProfileResponse.from(profile, jsonConverter);

        profile.updateDisplayInfo(
                request.displayName().strip(),
                request.speechBubbleText().strip(),
                request.descriptionLine1().strip(),
                request.descriptionLine2().strip(),
                request.descriptionLine3().strip(),
                imageUrlValidator.validateAndNormalize(request.imageUrl(), S3ImageDirectory.AVATARS, 500),
                jsonConverter.convertTagListToJson(request.tags())
        );

        AdminAvatarProfileResponse after = AdminAvatarProfileResponse.from(profile, jsonConverter);
        tagRegistrationRepository.registerNames(after.tags());
        auditService.record(adminUserId, "UPDATE", "AVATAR_PROFILE", profile.getId(), before, after);
        return after;
    }
}
