package com.dduru.gildongmu.admin.avatar.service;

import com.dduru.gildongmu.admin.audit.service.AdminAuditService;
import com.dduru.gildongmu.admin.avatar.dto.AdminAvatarProfileUpdateRequest;
import com.dduru.gildongmu.common.util.JsonConverter;
import com.dduru.gildongmu.common.validation.S3ImageUrlValidator;
import com.dduru.gildongmu.s3.enums.S3ImageDirectory;
import com.dduru.gildongmu.survey.domain.AvatarProfile;
import com.dduru.gildongmu.survey.domain.enums.AvatarType;
import com.dduru.gildongmu.survey.repository.AvatarProfileRepository;
import com.dduru.gildongmu.survey.repository.TravelStyleTagRegistrationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminAvatarProfileServiceTest {

    @Mock AvatarProfileRepository repository;
    @Mock JsonConverter jsonConverter;
    @Mock TravelStyleTagRegistrationRepository tagRegistrationRepository;
    @Mock AdminAuditService auditService;
    @Mock S3ImageUrlValidator imageUrlValidator;
    @InjectMocks AdminAvatarProfileService service;

    @Test
    void update_changesDisplayInfoButKeepsType() {
        AvatarProfile profile = AvatarProfile.builder()
                .avatarType(AvatarType.TTUR_POGUN).displayName("포근").speechBubbleText("기존")
                .descriptionLine1("1").descriptionLine2("2").descriptionLine3("3")
                .imageUrl("https://old").tags("[\"기존\"]").build();
        ReflectionTestUtils.setField(profile, "id", 1L);
        when(repository.getByAvatarTypeOrThrow(AvatarType.TTUR_POGUN)).thenReturn(profile);
        when(jsonConverter.convertJsonToList("[\"기존\"]")).thenReturn(List.of("기존"));
        when(jsonConverter.convertTagListToJson(List.of("차분", "계획"))).thenReturn("[\"차분\",\"계획\"]");
        when(jsonConverter.convertJsonToList("[\"차분\",\"계획\"]")).thenReturn(List.of("차분", "계획"));
        when(imageUrlValidator.validateAndNormalize("https://new", S3ImageDirectory.AVATARS, 500))
                .thenReturn("https://new");

        var result = service.update(AvatarType.TTUR_POGUN, 9L,
                new AdminAvatarProfileUpdateRequest("새 이름", "새 말풍선", "가", "나", "다",
                        "https://new", List.of("차분", "계획")));

        assertThat(result.avatarType()).isEqualTo(AvatarType.TTUR_POGUN);
        assertThat(result.displayName()).isEqualTo("새 이름");
        assertThat(result.imageUrl()).isEqualTo("https://new");
        assertThat(result.tags()).containsExactly("차분", "계획");
        verify(tagRegistrationRepository).registerNames(List.of("차분", "계획"));
        verify(auditService).record(org.mockito.ArgumentMatchers.eq(9L), org.mockito.ArgumentMatchers.eq("UPDATE"),
                org.mockito.ArgumentMatchers.eq("AVATAR_PROFILE"), org.mockito.ArgumentMatchers.eq(1L),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }
}
