package com.dduru.gildongmu.survey.domain;

import com.dduru.gildongmu.common.entity.BaseTimeEntity;
import com.dduru.gildongmu.user.domain.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "user_hidden_travel_style_tags", uniqueConstraints =
        @UniqueConstraint(name = "uk_hidden_travel_style_user_tag", columnNames = {"user_id", "travel_style_tag_id"}))
public class UserHiddenTravelStyleTag extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "travel_style_tag_id", nullable = false)
    private TravelStyleTag tag;

    private UserHiddenTravelStyleTag(User user, TravelStyleTag tag) {
        this.user = user;
        this.tag = tag;
    }

    public static UserHiddenTravelStyleTag hide(User user, TravelStyleTag tag) {
        return new UserHiddenTravelStyleTag(user, tag);
    }
}
