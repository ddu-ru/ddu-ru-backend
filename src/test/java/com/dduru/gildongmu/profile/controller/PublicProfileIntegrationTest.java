package com.dduru.gildongmu.profile.controller;

import com.dduru.gildongmu.block.domain.UserBlock;
import com.dduru.gildongmu.common.time.TimeProvider;
import com.dduru.gildongmu.destination.domain.Destination;
import com.dduru.gildongmu.like.domain.PostLike;
import com.dduru.gildongmu.post.domain.Post;
import com.dduru.gildongmu.post.domain.enums.CompanionType;
import com.dduru.gildongmu.post.domain.enums.PostStatus;
import com.dduru.gildongmu.profile.domain.Profile;
import com.dduru.gildongmu.profile.domain.enums.Gender;
import com.dduru.gildongmu.profile.domain.enums.ProfileImageType;
import com.dduru.gildongmu.recommendation.domain.UserRecommendationDestinationPreference;
import com.dduru.gildongmu.survey.domain.AvatarProfile;
import com.dduru.gildongmu.survey.domain.enums.AvatarType;
import com.dduru.gildongmu.user.domain.User;
import com.dduru.gildongmu.user.domain.enums.OauthType;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PublicProfileIntegrationTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 3, 15);
    private static final String PROFILE = "/api/v1/users/{userId}/profile";
    private static final String POSTS = "/api/v1/users/{userId}/posts";

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired EntityManager em;
    @MockitoBean TimeProvider timeProvider;

    private User viewer;
    private User author;
    private Profile profile;
    private Destination city;

    @BeforeEach
    void setUp() {
        when(timeProvider.today()).thenReturn(TODAY);
        viewer = user("viewer");
        author = user("author");
        profile = new Profile(author);
        profile.updateProfile("여행친구", null, ProfileImageType.DEFAULT, null, "반갑습니다");
        em.persist(profile);
        city = new Destination("JP", "일본", "도쿄", "tokyo.jpg");
        em.persist(city);
    }

    @Test
    void returnsOnlyPublicFieldsAndOrderedPreferences() throws Exception {
        profile.setupInitialProfile(Gender.M, null, TODAY.minusYears(30).plusDays(1));
        AvatarProfile avatar = AvatarProfile.builder().avatarType(AvatarType.TTUR_SWEET)
                .displayName("스윗").speechBubbleText("도시 산책").imageUrl("sweet.png")
                .descriptionLine1("1").descriptionLine2("2").descriptionLine3("3").tags("[\"private\"]").build();
        em.persist(avatar);
        profile.updateAvatar(avatar);
        // H2의 JSON 컬럼은 일반 문자열 바인딩 시 배열을 다시 문자열로 감싼다.
        jdbc.update("UPDATE avatar_profiles SET tags = ? FORMAT JSON WHERE id = ?", avatar.getTags(), avatar.getId());
        jdbc.update("INSERT INTO travel_style_tags (name, created_at, modified_at) VALUES ('private', NOW(), NOW())");
        Long tagId = jdbc.queryForObject("SELECT id FROM travel_style_tags WHERE name = 'private'", Long.class);
        Destination paris = new Destination("FR", "프랑스", "파리", "paris.jpg");
        em.persist(paris);
        em.persist(UserRecommendationDestinationPreference.city(author, paris, 2));
        em.persist(UserRecommendationDestinationPreference.city(author, city, 1));
        flushAndClear();

        mvc.perform(asViewer(PROFILE, author.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.travelStyle.tags[0]").value("private"));
        mvc.perform(patch("/api/v1/users/me/travel-style-tags/{tagId}", tagId)
                        .with(authentication(new UsernamePasswordAuthenticationToken(
                                author.getId().toString(), null, List.of())))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"isVisible\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.isVisible").value(false));
        flushAndClear();
        mvc.perform(asViewer(PROFILE, author.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userId").value(author.getId()))
                .andExpect(jsonPath("$.data.nickname").value("여행친구"))
                .andExpect(jsonPath("$.data.bio").value("반갑습니다"))
                .andExpect(jsonPath("$.data.profileImage.type").value("DEFAULT"))
                .andExpect(jsonPath("$.data.gender").value("M"))
                .andExpect(jsonPath("$.data.ageGroup").value("20대"))
                .andExpect(jsonPath("$.data.joinedYearMonth").value(
                        author.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy.MM"))))
                .andExpect(jsonPath("$.data.preferredDestinations[0].imageUrl").value("tokyo.jpg"))
                .andExpect(jsonPath("$.data.preferredDestinations[1].city").value("파리"))
                .andExpect(jsonPath("$.data.travelStyle.name").value("스윗"))
                .andExpect(jsonPath("$.data.travelStyle.description").value("도시 산책"))
                .andExpect(jsonPath("$.data.travelStyle.tags").isEmpty())
                .andExpect(jsonPath("$..phoneNumber").isEmpty())
                .andExpect(jsonPath("$..email").isEmpty())
                .andExpect(jsonPath("$..birthday").isEmpty())
                .andExpect(jsonPath("$..availableDates").isEmpty())
                .andExpect(jsonPath("$..unusedSuperHostTicketCount").isEmpty());

        when(timeProvider.today()).thenReturn(TODAY.plusDays(1));
        mvc.perform(asViewer(PROFILE, author.getId())).andExpect(jsonPath("$.data.ageGroup").value("30대"));
    }

    @Test
    void emptyProfileHasNoInventedStyleOrPosts() throws Exception {
        flushAndClear();
        mvc.perform(asViewer(PROFILE, author.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.travelStyle").value(nullValue()))
                .andExpect(jsonPath("$.data.ageGroup").value(nullValue()))
                .andExpect(jsonPath("$.data.gender").value(nullValue()))
                .andExpect(jsonPath("$.data.preferredDestinations").isEmpty())
                .andExpect(jsonPath("$.data.authoredPosts.totalPostCount").value(0))
                .andExpect(jsonPath("$.data.authoredPosts.posts").isEmpty())
                .andExpect(jsonPath("$.data.authoredPosts.hasNext").value(false))
                .andExpect(jsonPath("$.data.authoredPosts.nextCursor").value(nullValue()));
    }

    @Test
    void firstPageAndCursorShareVisibilityOrderAndViewerLikes() throws Exception {
        Post oldest = post(author);
        oldest.changeStatus(PostStatus.CLOSED);
        Post cursor = post(author);
        for (int i = 0; i < 8; i++) {
            post(author);
        }
        Post latest = post(author);
        latest.increaseLikes();
        em.persist(PostLike.createPostLike(viewer, latest));
        post(author).softDelete(author.getId(), TODAY.atStartOfDay());
        post(viewer);
        flushAndClear();

        mvc.perform(asViewer(PROFILE, author.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.authoredPosts.totalPostCount").value(11))
                .andExpect(jsonPath("$.data.authoredPosts.size").value(10))
                .andExpect(jsonPath("$.data.authoredPosts.hasNext").value(true))
                .andExpect(jsonPath("$.data.authoredPosts.nextCursor").value(cursor.getId()))
                .andExpect(jsonPath("$.data.authoredPosts.posts[0].id").value(latest.getId()))
                .andExpect(jsonPath("$.data.authoredPosts.posts[0].displayStatus").value("RECRUITING"))
                .andExpect(jsonPath("$.data.authoredPosts.posts[0].likeCount").value(1))
                .andExpect(jsonPath("$.data.authoredPosts.posts[0].viewCount").value(0))
                .andExpect(jsonPath("$.data.authoredPosts.posts[0].isLiked").value(true))
                .andExpect(jsonPath("$.data.authoredPosts.posts[1].isLiked").value(false));

        mvc.perform(asViewer(POSTS, author.getId()).param("cursor", cursor.getId().toString()).param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalPostCount").value(11))
                .andExpect(jsonPath("$.data.size").value(1))
                .andExpect(jsonPath("$.data.posts[0].id").value(oldest.getId()))
                .andExpect(jsonPath("$.data.posts[0].displayStatus").value("RECRUITMENT_CLOSED"))
                .andExpect(jsonPath("$.data.hasNext").value(false))
                .andExpect(jsonPath("$.data.nextCursor").value(nullValue()));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void eitherBlockDirectionHidesOnlyPosts(boolean viewerBlocks) throws Exception {
        post(author);
        em.persist(viewerBlocks ? UserBlock.create(viewer, author) : UserBlock.create(author, viewer));
        flushAndClear();
        mvc.perform(asViewer(PROFILE, author.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userId").value(author.getId()))
                .andExpect(jsonPath("$.data.isBlocked").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.data.authoredPosts.totalPostCount").value(0))
                .andExpect(jsonPath("$.data.authoredPosts.posts").isEmpty());
        mvc.perform(asViewer(POSTS, author.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalPostCount").value(0))
                .andExpect(jsonPath("$.data.posts").isEmpty())
                .andExpect(jsonPath("$.data.hasNext").value(false))
                .andExpect(jsonPath("$.data.nextCursor").value(nullValue()));
    }

    @Test
    void bothEndpointsRequireAuthenticationAndActiveProfileOwner() throws Exception {
        author.withdraw(TODAY.atStartOfDay());
        flushAndClear();
        for (String path : List.of(PROFILE, POSTS)) {
            mvc.perform(get(path, author.getId())).andExpect(status().isUnauthorized());
            for (Long id : List.of(author.getId(), Long.MAX_VALUE)) {
                mvc.perform(asViewer(path, id)).andExpect(status().isNotFound())
                        .andExpect(jsonPath("$.data.errorCode").value("USER_NOT_FOUND"));
            }
            mvc.perform(asViewer(path, viewer.getId())).andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.data.errorCode").value("PROFILE_NOT_FOUND"));
        }
    }

    @Test
    void openApiExposesOnlyPublicRequestParameters() throws Exception {
        String profilePath = "$.paths['" + PROFILE + "'].get";
        String postsPath = "$.paths['" + POSTS + "'].get";
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath(profilePath + ".responses['200']").exists())
                .andExpect(jsonPath(profilePath + ".responses['401']").exists())
                .andExpect(jsonPath(postsPath + ".responses['404']").exists())
                .andExpect(jsonPath(profilePath + ".parameters[*].name",
                        org.hamcrest.Matchers.contains("userId")))
                .andExpect(jsonPath(postsPath + ".parameters[*].name",
                        org.hamcrest.Matchers.containsInAnyOrder("userId", "cursor", "size")));
    }

    private MockHttpServletRequestBuilder asViewer(String path, Long id) {
        return get(path, id).with(authentication(
                new UsernamePasswordAuthenticationToken(viewer.getId().toString(), null, List.of())));
    }

    private User user(String name) {
        User user = User.builder().email(name + "@example.test").name(name).oauthId(name)
                .oauthType(OauthType.KAKAO).build();
        em.persist(user);
        return user;
    }

    private Post post(User owner) {
        Post post = Post.createPost(owner, city, "동행 모집", "도쿄 시내를 함께 걸으며 맛집을 찾아갈 동행을 구합니다.", TODAY.plusDays(3),
                TODAY.plusDays(5), 4, TODAY.plusDays(2), Gender.U, true, null, null,
                "photo.jpg", "[]", CompanionType.FULL);
        em.persist(post);
        return post;
    }

    private void flushAndClear() {
        em.flush();
        em.clear();
    }
}
