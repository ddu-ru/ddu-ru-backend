package com.dduru.gildongmu.superhost.service;

import com.dduru.gildongmu.superhost.exception.SuperHostTicketNotFoundException;
import com.dduru.gildongmu.support.concurrency.ConcurrentRequestRunner;
import com.dduru.gildongmu.support.concurrency.ConcurrentRequestResult;
import com.dduru.gildongmu.support.concurrency.ConcurrentRequestStatus;
import com.dduru.gildongmu.support.mysql.MySqlIntegrationTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static com.dduru.gildongmu.support.concurrency.ConcurrentRequestRunner.hasCause;

@DisplayName("슈퍼호스트 티켓 MySQL 동시성 통합 테스트")
@Import(SuperHostMySqlFixtureFactory.class)
class SuperHostMySqlConcurrencyIntegrationTest extends MySqlIntegrationTestSupport {

    @Autowired private SuperHostService superHostService;
    @Autowired private SuperHostMySqlFixtureFactory fixtures;

    @RepeatedTest(30)
    @DisplayName("서로 다른 게시글에 티켓 한 장을 동시에 적용하면 한 요청만 성공하고 다른 요청은 티켓 없음으로 종료한다")
    void concurrentApplicationsToDifferentPostsConsumeSingleTicketOnce() {
        var fixture = fixtures.ticket();
        var postIds = List.of(fixture.firstPostId(), fixture.secondPostId());

        var results = ConcurrentRequestRunner.run(
                List.of(
                        () -> superHostService.applyTicketToPost(fixture.userId(), fixture.firstPostId()),
                        () -> superHostService.applyTicketToPost(fixture.userId(), fixture.secondPostId())
                ),
                failure -> hasCause(failure, SuperHostTicketNotFoundException.class)
        );

        for (int index = 0; index < results.size(); index++) {
            var result = results.get(index);
            System.out.printf("ticket-contention postId=%d status=%s elapsedMicros=%d%n",
                    postIds.get(index), result.status(), result.elapsed().toNanos() / 1_000);
        }
        assertThat(results).filteredOn(result -> result.status() == ConcurrentRequestStatus.SUCCESS).hasSize(1);
        Long successfulPostId = results.get(0).status() == ConcurrentRequestStatus.SUCCESS
                ? fixture.firstPostId() : fixture.secondPostId();

        queryCommitted(() -> {
            assertThat(count("""
                    SELECT COUNT(*) FROM super_host_tickets
                    WHERE id = ? AND status = 'USED' AND used_at IS NOT NULL
                    """, fixture.ticketId())).isEqualTo(1);
            assertThat(count("SELECT COUNT(*) FROM super_host_tickets WHERE user_id = ? AND status = 'UNUSED'",
                    fixture.userId())).isZero();
            assertThat(count("SELECT COUNT(*) FROM super_host_exposures WHERE ticket_id = ?",
                    fixture.ticketId())).isEqualTo(1);
            Long exposedPostId = longValue(
                    "SELECT post_id FROM super_host_exposures WHERE ticket_id = ?", fixture.ticketId());
            assertThat(exposedPostId).isEqualTo(successfulPostId);
            return null;
        });

        assertThat(results).extracting(ConcurrentRequestResult::status)
                .containsExactlyInAnyOrder(
                        ConcurrentRequestStatus.SUCCESS,
                        ConcurrentRequestStatus.EXPECTED_BUSINESS_CONFLICT);
    }

}
