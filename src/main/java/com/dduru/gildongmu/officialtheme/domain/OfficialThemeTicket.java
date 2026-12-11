package com.dduru.gildongmu.officialtheme.domain;

import com.dduru.gildongmu.common.exception.ErrorCode;
import com.dduru.gildongmu.officialtheme.exception.OfficialThemeException;
import com.dduru.gildongmu.user.domain.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Getter
@Entity
@Table(name = "official_theme_tickets",
        uniqueConstraints = @UniqueConstraint(name = "uk_official_theme_ticket_event_user",
                columnNames = {"event_id", "user_id"}))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OfficialThemeTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id")
    private OfficialThemeEvent event;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 16)
    private Status status;

    @Column(nullable = false)
    private long claimVersion;

    @Column(nullable = false)
    private LocalDateTime issuedAt;

    private LocalDateTime cancelledAt;

    public static OfficialThemeTicket issue(OfficialThemeEvent event, User user, LocalDateTime now) {
        OfficialThemeTicket ticket = new OfficialThemeTicket();
        ticket.event = event;
        ticket.user = user;
        ticket.confirm(now);
        return ticket;
    }

    public void validateVersion(long expectedVersion) {
        if (claimVersion != expectedVersion) {
            throw new OfficialThemeException(ErrorCode.OFFICIAL_THEME_TICKET_VERSION_MISMATCH);
        }
    }

    public boolean isConfirmed() {
        return status == Status.CONFIRMED;
    }

    public void reissue(LocalDateTime now) {
        if (isConfirmed()) {
            throw new IllegalStateException("이미 확정된 공식 테마 행사 참가권입니다.");
        }
        confirm(now);
    }

    public void cancel(LocalDateTime now) {
        status = Status.CANCELLED;
        cancelledAt = now;
    }

    private void confirm(LocalDateTime now) {
        status = Status.CONFIRMED;
        claimVersion++;
        issuedAt = now;
        cancelledAt = null;
    }

    public enum Status {
        CONFIRMED, CANCELLED
    }
}
