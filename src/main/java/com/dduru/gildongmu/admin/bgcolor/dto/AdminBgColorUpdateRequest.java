package com.dduru.gildongmu.admin.bgcolor.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;

public record AdminBgColorUpdateRequest(
        String hexCode,
        @Min(1) Integer displayOrder
) {
    @AssertTrue(message = "수정할 색상 또는 노출 순서를 입력해주세요.")
    public boolean isNotEmpty() {
        return hexCode != null || displayOrder != null;
    }
}
