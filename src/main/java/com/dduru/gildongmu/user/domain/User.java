package com.dduru.gildongmu.user.domain;

import com.dduru.gildongmu.common.entity.BaseTimeEntity;
import com.dduru.gildongmu.profile.domain.Profile;
import com.dduru.gildongmu.user.domain.enums.OauthType;
import com.dduru.gildongmu.user.domain.enums.Role;
import com.dduru.gildongmu.user.domain.enums.UserStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseTimeEntity {
    private static final String WITHDRAWN_DISPLAY_NAME = "탈퇴한 사용자";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(name = "oauth_id", nullable = false, length = 100)
    private String oauthId;

    @Enumerated(EnumType.STRING)
    @Column(name = "oauth_type", nullable = false)
    private OauthType oauthType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.USER;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserStatus status = UserStatus.ACTIVE;

    @Column(name = "withdrawn_at")
    private LocalDateTime withdrawnAt;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Profile profile;

    @Column(name = "notification_enabled", nullable = false)
    private boolean notificationEnabled = true;

    @Builder
    public User(String email, String name, String oauthId, OauthType oauthType, Role role) {
        this.email = email;
        this.name = name;
        this.oauthId = oauthId;
        this.oauthType = oauthType;
        this.role = role != null ? role : Role.USER;
        this.status = UserStatus.ACTIVE;
        this.notificationEnabled = true;
    }

    public void updateNotificationEnabled(boolean enabled) {
        this.notificationEnabled = enabled;
    }

    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }

    public String getDisplayName() {
        if (!isActive()) {
            return WITHDRAWN_DISPLAY_NAME;
        }
        if (profile != null && profile.getNickname() != null && !profile.getNickname().isBlank()) {
            return profile.getNickname();
        }
        return name;
    }

    public void withdraw(LocalDateTime withdrawnAt) {
        if (!isActive()) {
            return;
        }
        this.status = UserStatus.WITHDRAWN;
        this.withdrawnAt = withdrawnAt;
        this.email = "withdrawn+%d@deleted.invalid".formatted(id);
        this.oauthId = "withdrawn:%d".formatted(id);
        this.name = WITHDRAWN_DISPLAY_NAME;
        this.notificationEnabled = false;
    }
}
