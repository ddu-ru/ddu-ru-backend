package com.dduru.gildongmu.officialtheme.dto.response;

public record OfficialThemeBannerResponse(boolean visible, String title, String imageUrl, String target) {
    public static OfficialThemeBannerResponse forImage(String imageUrl) {
        return new OfficialThemeBannerResponse(true, "뚜르 공식 테마 동행", imageUrl, "OFFICIAL_THEME_EVENTS");
    }

    public static OfficialThemeBannerResponse hidden() {
        return new OfficialThemeBannerResponse(false, null, null, null);
    }
}
