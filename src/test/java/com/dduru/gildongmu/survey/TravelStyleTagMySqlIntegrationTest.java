package com.dduru.gildongmu.survey;

import com.dduru.gildongmu.admin.avatar.dto.AdminAvatarProfileUpdateRequest;
import com.dduru.gildongmu.admin.avatar.service.AdminAvatarProfileService;
import com.dduru.gildongmu.block.domain.UserBlock;
import com.dduru.gildongmu.common.util.JsonConverter;
import com.dduru.gildongmu.block.repository.UserBlockRepository;
import com.dduru.gildongmu.profile.domain.Profile;
import com.dduru.gildongmu.profile.repository.ProfileRepository;
import com.dduru.gildongmu.profile.service.ProfileManagementService;
import com.dduru.gildongmu.support.concurrency.ConcurrentRequestRunner;
import com.dduru.gildongmu.support.concurrency.ConcurrentRequestStatus;
import com.dduru.gildongmu.support.mysql.MySqlIntegrationTestSupport;
import com.dduru.gildongmu.survey.domain.enums.AvatarType;
import com.dduru.gildongmu.survey.dto.request.TravelStyleTagVisibilityRequest;
import com.dduru.gildongmu.survey.dto.response.TravelStyleTagResponse;
import com.dduru.gildongmu.survey.exception.TravelStyleTagNotFoundException;
import com.dduru.gildongmu.survey.repository.AvatarProfileRepository;
import com.dduru.gildongmu.survey.repository.TravelStyleTagRegistrationRepository;
import com.dduru.gildongmu.survey.repository.TravelStyleTagRepository;
import com.dduru.gildongmu.survey.service.TravelStyleTagQueryService;
import com.dduru.gildongmu.survey.service.TravelStyleTagService;
import com.dduru.gildongmu.survey.support.DevTravelStyleTagInitializer;
import com.dduru.gildongmu.user.domain.User;
import com.dduru.gildongmu.user.domain.enums.OauthType;
import com.dduru.gildongmu.user.repository.UserRepository;
import com.dduru.gildongmu.user.repository.UserWithdrawalDataRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static com.dduru.gildongmu.survey.domain.enums.AvatarType.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.contains;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
class TravelStyleTagMySqlIntegrationTest extends MySqlIntegrationTestSupport {

    private static final String TAGS = "/api/v1/users/me/travel-style-tags";
    private static final String PROFILE = "/api/v1/users/{id}/profile";
    private static final String HIDDEN_COUNT = "SELECT COUNT(*) FROM user_hidden_travel_style_tags WHERE user_id = ?";

    @Autowired private MockMvc mvc;
    @Autowired private UserRepository users;
    @Autowired private ProfileRepository profiles;
    @Autowired private AvatarProfileRepository avatars;
    @Autowired private UserBlockRepository blocks;
    @Autowired private TravelStyleTagQueryService queries;
    @Autowired private TravelStyleTagService settings;
    @Autowired private ProfileManagementService profileManagement;
    @Autowired private AdminAvatarProfileService admin;
    @Autowired private UserWithdrawalDataRepository withdrawal;
    @Autowired private JdbcTemplate jdbc;

    @Test
    @Transactional
    void devInitializationAddsOnlyMissingNamesAndPreservesExistingIds(
            @Autowired TravelStyleTagRepository catalog,
            @Autowired TravelStyleTagRegistrationRepository registration,
            @Autowired JsonConverter jsonConverter
    ) {
        long existing = tagId("도전정신");
        jdbc.update("UPDATE avatar_profiles SET tags = JSON_ARRAY('도전정신', '새로등록') WHERE avatar_type = 'TTUR_SWEET'");
        var initializer = new DevTravelStyleTagInitializer(avatars, catalog, registration, jsonConverter);
        initializer.run(null);
        long added = tagId("새로등록");
        initializer.run(null);
        assertThat(tagId("새로등록")).isEqualTo(added);
        assertThat(tagId("도전정신")).isEqualTo(existing);
    }

    @Test
    void seededNamesAndVisibilityAreIndependentEvenWhenBlocked() throws Exception {
        User owner = member(TTUR_SWEET);
        User viewer = member(TTUR_SWEET);
        long challenge = tagId("도전정신");
        assertThat(count("SELECT COUNT(*) FROM travel_style_tags WHERE name = '도전정신'")).isOne();
        mvc.perform(get(TAGS).with(as(owner)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.tags[*].name", contains("열정적", "도전정신", "적극적")))
                .andExpect(jsonPath("$.data.tags[*].isVisible", contains(true, true, true)))
                .andExpect(jsonPath("$.data.tags[1].tagId").value(challenge));
        for (int i = 0; i < 2; i++) {
            mvc.perform(patch(TAGS + "/{id}", challenge).with(as(owner))
                            .contentType(APPLICATION_JSON).content("{\"isVisible\":false}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.tagId").value(challenge))
                    .andExpect(jsonPath("$.data.name").value("도전정신"))
                    .andExpect(jsonPath("$.data.isVisible").value(false));
        }
        assertThat(count(HIDDEN_COUNT, owner.getId())).isOne();
        mvc.perform(get(TAGS).with(as(owner)))
                .andExpect(jsonPath("$.data.tags[*].isVisible", contains(true, false, true)));
        mvc.perform(get(TAGS).with(as(viewer)))
                .andExpect(jsonPath("$.data.tags[*].isVisible", contains(true, true, true)));
        mvc.perform(get("/api/v1/users/me/overview").with(as(owner)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.travelStyleSummary.tags", contains("열정적", "도전정신", "적극적")));
        blocks.save(UserBlock.create(viewer, owner));
        mvc.perform(get(PROFILE, owner.getId()).with(as(viewer)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.travelStyle.tags", contains("열정적", "적극적")))
                .andExpect(jsonPath("$..tagId").isEmpty())
                .andExpect(jsonPath("$..isVisible").isEmpty());
        change(owner, tagId("열정적"), false);
        change(owner, tagId("적극적"), false);
        mvc.perform(get(PROFILE, owner.getId()).with(as(viewer)))
                .andExpect(jsonPath("$.data.travelStyle.name").value("스윗"))
                .andExpect(jsonPath("$.data.travelStyle.tags").isEmpty());
        change(owner, challenge, true);
        change(owner, challenge, true);
        mvc.perform(get(PROFILE, owner.getId()).with(as(viewer)))
                .andExpect(jsonPath("$.data.travelStyle.tags", contains("도전정신")));
    }

    @Test
    void retestUsesCurrentAvatarAndRetainsHiddenNamesAcrossAbsence() {
        User user = member(TTUR_SWEET);
        long challenge = tagId("도전정신");
        change(user, challenge, false);
        switchAvatar(user, TTUR_LUNA);
        assertThat(tags(user)).extracting(TravelStyleTagResponse::name)
                .containsExactly("개방적", "도전정신", "자유로움");
        assertThat(tags(user)).extracting(TravelStyleTagResponse::isVisible).containsExactly(true, false, true);
        switchAvatar(user, TTUR_POGUN);
        assertThatThrownBy(() -> change(user, challenge, true)).isInstanceOf(TravelStyleTagNotFoundException.class);
        switchAvatar(user, TTUR_SWEET);
        assertThat(tags(user).get(1)).isEqualTo(new TravelStyleTagResponse(challenge, "도전정신", false));
    }

    @Test
    @Transactional
    void adminChangesOrderAndMembershipWithoutChangingExistingIds() {
        User owner = member(TTUR_SWEET);
        long id = tagId("도전정신");
        change(owner, id, false);
        updateTags(owner, List.of("새스타일", "열정적"));
        assertThat(tags(owner)).extracting(TravelStyleTagResponse::name).containsExactly("새스타일", "열정적");
        updateTags(owner, List.of(" 도전정신 ", "새스타일", "도전정신"));
        assertThat(tags(owner)).containsExactly(new TravelStyleTagResponse(id, "도전정신", false),
                new TravelStyleTagResponse(tagId("새스타일"), "새스타일", true));
    }

    @Test
    void concurrentRequestsKeepOneHiddenRowAndWithdrawalRemovesIt() {
        User user = member(TTUR_SWEET);
        long id = tagId("열정적");
        var results = ConcurrentRequestRunner.run(List.of(
                () -> change(user, id, false), () -> change(user, id, false),
                () -> change(user, id, false), () -> change(user, id, false)
        ), failure -> false);
        assertThat(results).allSatisfy(result -> assertThat(result.status()).isEqualTo(ConcurrentRequestStatus.SUCCESS));
        assertThat(count(HIDDEN_COUNT, user.getId())).isOne();
        String insert = """
                INSERT INTO user_hidden_travel_style_tags (user_id, travel_style_tag_id, created_at, modified_at)
                VALUES (?, ?, NOW(), NOW())
                """;
        assertThatThrownBy(() -> jdbc.update(insert, user.getId(), id)).isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update(insert, user.getId(), Long.MAX_VALUE))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update(insert, Long.MAX_VALUE, id)).isInstanceOf(DataIntegrityViolationException.class);
        withdrawal.deletePrivateData(user.getId());
        assertThat(count(HIDDEN_COUNT, user.getId())).isZero();
    }

    @Test
    void incompleteSurveyAndUnassignedTagsNeverGrantAccess() throws Exception {
        User user = member(null);
        mvc.perform(get(TAGS).with(as(user))).andExpect(status().isOk()).andExpect(jsonPath("$.data.tags").isEmpty());
        for (long id : List.of(tagId("도전정신"), Long.MAX_VALUE)) {
            mvc.perform(patch(TAGS + "/{id}", id).with(as(user)).contentType(APPLICATION_JSON)
                            .content("{\"isVisible\":false}"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.data.errorCode").value("TRAVEL_STYLE_TAG_NOT_FOUND"));
        }
        assertThat(count(HIDDEN_COUNT, user.getId())).isZero();
    }

    private void updateTags(User user, List<String> names) {
        admin.update(TTUR_SWEET, user.getId(), new AdminAvatarProfileUpdateRequest(
                "스윗", "말풍선", "가", "나", "다",
                "https://dummy-bucket.s3.ap-northeast-2.amazonaws.com/avatar/sweet.png", names));
    }

    private User member(AvatarType type) {
        String key = UUID.randomUUID().toString();
        User user = users.save(User.builder().email(key + "@example.test").name("여행자")
                .oauthId(key).oauthType(OauthType.KAKAO).build());
        Profile profile = new Profile(user);
        if (type != null) {
            profile.updateAvatar(avatars.getByAvatarTypeOrThrow(type));
        }
        profiles.saveAndFlush(profile);
        return user;
    }

    private void switchAvatar(User user, AvatarType type) {
        profileManagement.updateAvatar(user.getId(), avatars.getByAvatarTypeOrThrow(type).getId());
    }

    private List<TravelStyleTagResponse> tags(User user) {
        return queries.getMyTags(user.getId()).tags();
    }

    private void change(User user, long id, boolean visible) {
        settings.updateVisibility(user.getId(), id, new TravelStyleTagVisibilityRequest(visible));
    }

    private long tagId(String name) {
        return longValue("SELECT id FROM travel_style_tags WHERE name = ?", name);
    }

    private RequestPostProcessor as(User user) {
        return authentication(new UsernamePasswordAuthenticationToken(user.getId().toString(), null, List.of()));
    }
}
