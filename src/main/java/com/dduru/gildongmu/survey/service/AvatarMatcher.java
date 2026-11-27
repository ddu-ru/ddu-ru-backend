package com.dduru.gildongmu.survey.service;

import com.dduru.gildongmu.survey.domain.enums.AvatarType;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AvatarMatcher {

    private static final double THRESHOLD = 5.0;

    // 리듬·소비·활동량 순서로 분류하고 각 행은 수용, 주도 순서로 둔다.
    private static final List<AvatarType> AVATARS_BY_TENDENCY = List.of(
            AvatarType.TTUR_POSEUL, AvatarType.TTUR_POGUN,  // 계획 · 합리 · 느긋
            AvatarType.TTUR_DASOM, AvatarType.TTUR_TTORANG, // 계획 · 합리 · 부지런
            AvatarType.TTUR_SODAM, AvatarType.TTUR_MUDI,   // 계획 · 경험 · 느긋
            AvatarType.TTUR_DUDU, AvatarType.TTUR_SWEET,   // 계획 · 경험 · 부지런
            AvatarType.TTUR_BONGBONG, AvatarType.TTUR_MALLANG, // 즉흥 · 합리 · 느긋
            AvatarType.TTUR_MARU, AvatarType.TTUR_BEOMI,   // 즉흥 · 합리 · 부지런
            AvatarType.TTUR_HARAM, AvatarType.TTUR_GLIM,   // 즉흥 · 경험 · 느긋
            AvatarType.TTUR_LUNA, AvatarType.TTUR_SPARK    // 즉흥 · 경험 · 부지런
    );

    public AvatarType match(double rhythmScore, double energyScore, double consumptionScore, double decisionScore) {
        int index = (rhythmScore >= THRESHOLD ? 8 : 0)
                + (consumptionScore >= THRESHOLD ? 4 : 0)
                + (energyScore >= THRESHOLD ? 2 : 0)
                + (decisionScore >= THRESHOLD ? 1 : 0);
        return AVATARS_BY_TENDENCY.get(index);
    }
}
