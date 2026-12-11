package com.dduru.gildongmu.officialtheme;

import com.dduru.gildongmu.common.exception.ErrorCode;
import com.dduru.gildongmu.common.jwt.JwtTokenProvider;
import com.dduru.gildongmu.destination.domain.Destination;
import com.dduru.gildongmu.destination.repository.DestinationRepository;
import com.dduru.gildongmu.officialtheme.domain.OfficialThemeEvent;
import com.dduru.gildongmu.officialtheme.domain.OfficialThemeEventDetails;
import com.dduru.gildongmu.officialtheme.domain.OfficialThemeTicket;
import com.dduru.gildongmu.officialtheme.exception.OfficialThemeException;
import com.dduru.gildongmu.officialtheme.repository.OfficialThemeEventRepository;
import com.dduru.gildongmu.officialtheme.repository.OfficialThemeTicketRepository;
import com.dduru.gildongmu.officialtheme.service.OfficialThemeTicketService;
import com.dduru.gildongmu.support.concurrency.ConcurrentRequestRunner;
import com.dduru.gildongmu.support.mysql.MySqlIntegrationTestSupport;
import com.dduru.gildongmu.user.domain.User;
import com.dduru.gildongmu.user.domain.enums.OauthType;
import com.dduru.gildongmu.user.domain.enums.Role;
import com.dduru.gildongmu.user.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.actuate.observability.AutoConfigureObservability;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.SQLException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("official-theme-observability")
@AutoConfigureMockMvc
@AutoConfigureObservability
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "server.address=127.0.0.1",
        "jwt.expiration=600000",
        "jwt.secret=b2ZmaWNpYWwtdGhlbWUtaW50ZWdyYXRpb24tdGVzdC1vbmx5LWtleS1mb3ItbG9jYWwtdG9tY2F0LXNpZ25pbmc="
})
class OfficialThemeEventMySqlIntegrationTest extends MySqlIntegrationTestSupport {

    private static final String EVENTS = "/api/v1/official-theme-events";
    private static final String ADMIN_EVENTS = "/api/v1/admin/official-theme-events";
    private static final String TICKET = EVENTS + "/{id}/my-ticket";
    private static final String IMAGE = "https://dummy-bucket.s3.ap-northeast-2.amazonaws.com/posts/theme.png";
    private static final String SOLD_OUT = "OFFICIAL_THEME_SOLD_OUT";
    private static final AtomicInteger SEQUENCE = new AtomicInteger();

    private final HttpClient http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5)).build();

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private JwtTokenProvider jwt;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private DestinationRepository destinations;
    @Autowired private UserRepository users;
    @Autowired private OfficialThemeEventRepository events;
    @Autowired private OfficialThemeTicketService claims;
    @MockitoSpyBean private OfficialThemeTicketRepository tickets;
    @LocalServerPort private int port;

    @BeforeEach
    void issueTokensUsingWallClock() {
        when(timeProvider.instant()).thenAnswer(invocation -> Instant.now());
    }

    @Test
    void administratorsPublishDraftsWithAuditAndPublicClientsUseIndependentContracts() throws Exception {
        var destination = destination();
        var admin = user(Role.ADMIN);
        var member = user(Role.USER);
        var auth = bearer(admin);

        mvc.perform(get("/api/v1/home"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userAccessStatus").value("GUEST"))
                .andExpect(jsonPath("$.data.sections.length()").value(6))
                .andExpect(jsonPath("$.data.officialThemeBanner").doesNotHaveJsonPath());

        mvc.perform(post(ADMIN_EVENTS).header(AUTHORIZATION, bearer(member))
                        .contentType(APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        mvc.perform(post(ADMIN_EVENTS).header(AUTHORIZATION, auth)
                        .contentType(APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.data.errorCode").value("INVALID_INPUT_VALUE"));

        var body = Map.of(
                "destinationId", destination.getId(), "title", " 부산 야경 산책 ", "description", " 밤 산책입니다. ",
                "imageUrl", IMAGE, "meetingLocation", " 부산역 ", "capacity", 12,
                "applicationOpensAt", FIXED_NOW.plusHours(1), "applicationClosesAt", FIXED_NOW.plusHours(2),
                "eventStartsAt", FIXED_NOW.plusDays(1), "eventEndsAt", FIXED_NOW.plusDays(1).plusHours(2));
        var created = mvc.perform(post(ADMIN_EVENTS).header(AUTHORIZATION, auth)
                        .contentType(APPLICATION_JSON).content(json.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.publicationStatus").value("DRAFT"))
                .andExpect(jsonPath("$.data.title").value("부산 야경 산책"))
                .andReturn().getResponse();
        long eventId = json.readTree(created.getContentAsByteArray()).path("data").path("eventId").asLong();

        mvc.perform(get(EVENTS + "/{id}", eventId)).andExpect(status().isNotFound());
        mvc.perform(put(TICKET, eventId).header(AUTHORIZATION, bearer(member))
                        .contentType(APPLICATION_JSON).content("{\"expectedVersion\":0}"))
                .andExpect(status().isNotFound());
        mvc.perform(patch(ADMIN_EVENTS + "/{id}", eventId).header(AUTHORIZATION, auth)
                        .contentType(APPLICATION_JSON).content("{\"meetingLocation\":\" 해운대역 \"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.meetingLocation").value("해운대역"));
        for (int i = 0; i < 2; i++) {
            mvc.perform(post(ADMIN_EVENTS + "/{id}/publish", eventId).header(AUTHORIZATION, auth))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.data.publicationStatus").value("PUBLISHED"));
        }
        mvc.perform(patch(ADMIN_EVENTS + "/{id}", eventId).header(AUTHORIZATION, auth)
                        .contentType(APPLICATION_JSON).content("{\"capacity\":20}"))
                .andExpect(status().isConflict());
        mvc.perform(get(EVENTS + "/banner"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.visible").value(true))
                .andExpect(jsonPath("$.data.target").value("OFFICIAL_THEME_EVENTS"));
        mvc.perform(get(EVENTS))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.size").value(20))
                .andExpect(jsonPath("$.data.content[0].eventId").value(eventId))
                .andExpect(jsonPath("$.data.content[0].applicationStatus").value("UPCOMING"));
        mvc.perform(get(EVENTS + "/{id}", eventId))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.description").value("밤 산책입니다."))
                .andExpect(jsonPath("$.data.event.remainingSeats").value(12));

        assertThat(queryCommitted(() -> jdbc.queryForList("""
                SELECT action FROM admin_audit_logs
                WHERE target_type = 'OFFICIAL_THEME_EVENT' AND target_id = ? AND actor_user_id = ?
                ORDER BY id
                """, String.class, eventId, admin.getId()))).containsExactly("CREATE", "UPDATE", "PUBLISH");
    }

    @Test
    void ticketContractCoversTimeBoundariesPersonalizationAndStaleRequests() throws Exception {
        var event = openEvent(1);
        long id = event.getId();
        var member = user(Role.USER);
        var another = user(Role.USER);
        String auth = bearer(member);

        mvc.perform(put(TICKET, id).contentType(APPLICATION_JSON).content("{\"expectedVersion\":0}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get(EVENTS).param("page", "-1"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.data.errorCode").value("INVALID_INPUT_VALUE"));
        mvc.perform(put(TICKET, id).header(AUTHORIZATION, auth).contentType(APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(delete(TICKET, id).header(AUTHORIZATION, auth)).andExpect(status().isBadRequest());

        when(timeProvider.now()).thenReturn(FIXED_NOW.minusNanos(1));
        mvc.perform(put(TICKET, id).header(AUTHORIZATION, auth)
                        .contentType(APPLICATION_JSON).content("{\"expectedVersion\":0}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.data.errorCode").value("OFFICIAL_THEME_NOT_OPEN"));

        when(timeProvider.now()).thenReturn(FIXED_NOW);
        mvc.perform(put(TICKET, id).header(AUTHORIZATION, auth)
                        .contentType(APPLICATION_JSON).content("{\"expectedVersion\":0}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.version").value(1));
        mvc.perform(put(TICKET, id).header(AUTHORIZATION, auth)
                        .contentType(APPLICATION_JSON).content("{\"expectedVersion\":0}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.version").value(1));
        mvc.perform(put(TICKET, id).header(AUTHORIZATION, bearer(another))
                        .contentType(APPLICATION_JSON).content("{\"expectedVersion\":0}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.data.errorCode").value(SOLD_OUT));
        mvc.perform(get(EVENTS + "/{id}", id).header(AUTHORIZATION, auth))
                .andExpect(status().isOk()).andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.data.event.applicationStatus").value("SOLD_OUT"))
                .andExpect(jsonPath("$.data.event.myTicket.status").value("CONFIRMED"));
        mvc.perform(get(EVENTS + "/{id}", id).header(AUTHORIZATION, bearer(another)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.event.myTicket").doesNotExist());
        mvc.perform(get(EVENTS + "/{id}", id))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.event.myTicket").doesNotExist());
        mvc.perform(delete(TICKET, id).header(AUTHORIZATION, bearer(another)).param("version", "1"))
                .andExpect(status().isNotFound());

        for (int i = 0; i < 2; i++) {
            mvc.perform(delete(TICKET, id).header(AUTHORIZATION, auth).param("version", "1"))
                    .andExpect(status().isNoContent()).andExpect(content().string(""));
        }
        assertState(id, List.of());
        mvc.perform(put(TICKET, id).header(AUTHORIZATION, auth)
                        .contentType(APPLICATION_JSON).content("{\"expectedVersion\":0}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.data.errorCode").value("OFFICIAL_THEME_TICKET_VERSION_MISMATCH"));
        mvc.perform(put(TICKET, id).header(AUTHORIZATION, auth)
                        .contentType(APPLICATION_JSON).content("{\"expectedVersion\":1}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.version").value(2));
        mvc.perform(delete(TICKET, id).header(AUTHORIZATION, auth).param("version", "1"))
                .andExpect(status().isConflict());

        when(timeProvider.now()).thenReturn(event.getDetails().getApplicationClosesAt());
        mvc.perform(delete(TICKET, id).header(AUTHORIZATION, auth).param("version", "2"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.data.errorCode").value("OFFICIAL_THEME_CLOSED"));
        mvc.perform(put(TICKET, id).header(AUTHORIZATION, bearer(another))
                        .contentType(APPLICATION_JSON).content("{\"expectedVersion\":0}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.data.errorCode").value("OFFICIAL_THEME_CLOSED"));
        assertState(id, List.of(member.getId()));
    }

    @Test
    void simultaneousRetriesAndCancellationPreserveTheSeatInvariant() {
        long eventId = openEvent(1).getId();
        long first = user(Role.USER).getId();
        long second = user(Role.USER).getId();
        var results = new ConcurrentLinkedQueue<OfficialThemeTicketService.ClaimResult>();
        var duplicate = ConcurrentRequestRunner.run(List.of(
                () -> results.add(claims.claim(eventId, first, 0)),
                () -> results.add(claims.claim(eventId, first, 0))
        ), failure -> false);

        assertThat(duplicate).allSatisfy(result -> assertThat(result.failure()).isNull());
        assertThat(results).extracting(OfficialThemeTicketService.ClaimResult::issued).containsExactlyInAnyOrder(true, false);
        assertThat(results).extracting(result -> result.ticket().ticketId()).containsOnly(results.element().ticket().ticketId());
        assertState(eventId, List.of(first));

        var contender = new ConcurrentLinkedQueue<OfficialThemeTicketService.ClaimResult>();
        var cancellation = ConcurrentRequestRunner.run(List.of(
                () -> claims.cancel(eventId, first, 1),
                () -> contender.add(claims.claim(eventId, second, 0))
        ), failure -> failure instanceof OfficialThemeException conflict && conflict.getErrorCode() == ErrorCode.OFFICIAL_THEME_SOLD_OUT);
        assertThat(cancellation.get(0).failure()).isNull();
        if (contender.isEmpty()) {
            assertThat(cancellation.get(1).failure()).isInstanceOfSatisfying(OfficialThemeException.class,
                    conflict -> assertThat(conflict.getErrorCode()).isEqualTo(ErrorCode.OFFICIAL_THEME_SOLD_OUT));
            assertState(eventId, List.of());
        } else {
            assertState(eventId, List.of(second));
        }
    }

    @Test
    void differentUsersContendForTheLastSeatAndDatabaseConstraintsRejectInvalidWrites() {
        long eventId = openEvent(2).getId();
        long existing = user(Role.USER).getId();
        long first = user(Role.USER).getId();
        long second = user(Role.USER).getId();
        claims.claim(eventId, existing, 0);
        var winners = new ConcurrentLinkedQueue<Long>();
        var results = ConcurrentRequestRunner.run(List.of(
                () -> {
                    claims.claim(eventId, first, 0);
                    winners.add(first);
                },
                () -> {
                    claims.claim(eventId, second, 0);
                    winners.add(second);
                }
        ), failure -> failure instanceof OfficialThemeException conflict
                && conflict.getErrorCode() == ErrorCode.OFFICIAL_THEME_SOLD_OUT);

        assertThat(winners).hasSize(1);
        assertThat(results.stream().filter(result -> result.failure() != null).toList())
                .singleElement().satisfies(result -> assertThat(result.failure())
                        .isInstanceOfSatisfying(OfficialThemeException.class,
                                conflict -> assertThat(conflict.getErrorCode()).isEqualTo(ErrorCode.OFFICIAL_THEME_SOLD_OUT)));
        assertThatThrownBy(() -> jdbc.update("UPDATE official_theme_events SET confirmed_count = 3 WHERE id = ?", eventId))
                .hasRootCauseInstanceOf(SQLException.class).hasMessageContaining("chk_official_theme_capacity");
        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO official_theme_tickets (event_id, user_id, status, claim_version, issued_at)
                VALUES (?, ?, 'CONFIRMED', 1, CURRENT_TIMESTAMP)
                """, eventId, existing)).isInstanceOf(DataIntegrityViolationException.class);
        assertState(eventId, List.of(existing, winners.element()));
    }

    @Test
    void swaggerAndProtectedMetricsExposeTheNewContracts() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['" + EVENTS + "/{eventId}/my-ticket'].put.responses['201']").exists())
                .andExpect(jsonPath("$.paths['" + ADMIN_EVENTS + "/{eventId}/publish'].post.responses['200']").exists());
        var listRequest = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + EVENTS)).GET().build();
        assertThat(http.send(listRequest, HttpResponse.BodyHandlers.discarding()).statusCode()).isEqualTo(200);
        mvc.perform(get("/actuator/prometheus")).andExpect(status().isUnauthorized());
        mvc.perform(get("/actuator/prometheus").header(AUTHORIZATION, bearer(user(Role.USER))))
                .andExpect(status().isForbidden());
        mvc.perform(get("/actuator/prometheus").header(AUTHORIZATION, bearer(user(Role.ADMIN))))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("hikaricp_connections_pending")))
                .andExpect(content().string(containsString("http_server_requests_seconds_bucket")));
    }

    @Test
    void ticketWriteFailureRollsBackTheSeat() {
        long eventId = openEvent(1).getId();
        long userId = user(Role.USER).getId();
        doThrow(new DataIntegrityViolationException("fixture write failure")).when(tickets).save(any(OfficialThemeTicket.class));

        assertThatThrownBy(() -> claims.claim(eventId, userId, 0)).isInstanceOf(DataIntegrityViolationException.class);
        assertState(eventId, List.of());
    }

    @Test
    void fiveHttpBurstsOfOneHundredUsersConfirmExactlyTwelvePerEvent() {
        var applicants = users.saveAll(IntStream.range(0, 100).mapToObj(index -> newUser(Role.USER)).toList());
        for (int round = 1; round <= 5; round++) {
            long eventId = openEvent(12).getId();
            var responses = new ConcurrentLinkedQueue<BurstResponse>();
            var requests = applicants.stream().<ConcurrentRequestRunner.ThrowingRunnable>map(user -> {
                String auth = bearer(user);
                return () -> responses.add(sendClaim(eventId, user.getId(), auth));
            }).toList();
            var execution = ConcurrentRequestRunner.run(requests, failure -> false);

            assertThat(execution).allSatisfy(result -> assertThat(result.failure()).isNull());
            assertThat(responses).hasSize(100);
            var issued = responses.stream().filter(response -> response.status() == 201).toList();
            var soldOut = responses.stream().filter(response -> response.status() == 409
                    && SOLD_OUT.equals(response.errorCode())).toList();
            assertThat(issued).hasSize(12);
            assertThat(soldOut).hasSize(88);
            assertState(eventId, issued.stream().map(BurstResponse::userId).toList());
            System.out.printf("THEME_BURST round=%d event=%d issued=%d soldOut=%d issuedP95Ms=%d soldOutP95Ms=%d%n",
                    round, eventId, issued.size(), soldOut.size(), percentile95(issued), percentile95(soldOut));
        }
    }

    private BurstResponse sendClaim(long eventId, long userId, String auth) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + EVENTS + "/" + eventId + "/my-ticket"))
                .timeout(Duration.ofSeconds(20)).header("Content-Type", "application/json")
                .header(AUTHORIZATION, auth).PUT(HttpRequest.BodyPublishers.ofString("{\"expectedVersion\":0}")).build();
        long start = System.nanoTime();
        var response = http.send(request, HttpResponse.BodyHandlers.ofString());
        long elapsed = Duration.ofNanos(System.nanoTime() - start).toMillis();
        var data = json.readTree(response.body()).path("data");
        return new BurstResponse(userId, response.statusCode(), data.path("errorCode").asText(), elapsed);
    }

    private long percentile95(List<BurstResponse> responses) {
        return responses.stream().mapToLong(BurstResponse::elapsedMs).sorted().toArray()[(int) Math.ceil(responses.size() * .95) - 1];
    }

    private void assertState(long eventId, List<Long> expectedUsers) {
        queryCommitted(() -> {
            assertThat(integer("SELECT confirmed_count FROM official_theme_events WHERE id = ?", eventId))
                    .isEqualTo(expectedUsers.size());
            assertThat(jdbc.queryForList("""
                    SELECT user_id FROM official_theme_tickets WHERE event_id = ? AND status = 'CONFIRMED'
                    """, Long.class, eventId)).containsExactlyInAnyOrderElementsOf(expectedUsers);
            return null;
        });
    }

    private OfficialThemeEvent openEvent(int capacity) {
        LocalDateTime closesAt = FIXED_NOW.plusHours(1);
        var event = OfficialThemeEvent.draft(destination(), new OfficialThemeEventDetails(
                "공식 테마 테스트", "여행지 탐방", IMAGE, "부산역", capacity, FIXED_NOW,
                closesAt, closesAt.plusHours(1), closesAt.plusHours(3)));
        event.publish(FIXED_NOW);
        return events.save(event);
    }

    private Destination destination() {
        return destinations.save(new Destination("KR", "대한민국", "공식테마-" + SEQUENCE.incrementAndGet(), null));
    }

    private User user(Role role) {
        return users.save(newUser(role));
    }

    private User newUser(Role role) {
        String key = "official-theme-" + SEQUENCE.incrementAndGet();
        return User.builder().email(key + "@example.test").name(key).oauthId(key).oauthType(OauthType.GOOGLE).role(role).build();
    }

    private String bearer(User user) {
        return "Bearer " + jwt.createToken(user.getId(), user.getRole());
    }

    private record BurstResponse(long userId, int status, String errorCode, long elapsedMs) {
    }
}
