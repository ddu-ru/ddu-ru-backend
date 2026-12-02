package com.dduru.gildongmu.admin.bgcolor.dto;

import com.dduru.gildongmu.profile.domain.BgColor;

public record AdminBgColorResponse(
        Long id,
        String hexCode,
        int displayOrder,
        long profileCount
) {
    public static AdminBgColorResponse of(BgColor color, long profileCount) {
        return new AdminBgColorResponse(color.getId(), color.getHexCode(), color.getDisplayOrder(), profileCount);
    }
}
