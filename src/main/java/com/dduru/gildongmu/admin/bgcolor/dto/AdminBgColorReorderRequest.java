package com.dduru.gildongmu.admin.bgcolor.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record AdminBgColorReorderRequest(
        @NotEmpty List<@NotNull Long> bgColorIds
) {
}
