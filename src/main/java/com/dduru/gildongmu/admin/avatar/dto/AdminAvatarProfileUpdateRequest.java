package com.dduru.gildongmu.admin.avatar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record AdminAvatarProfileUpdateRequest(
        @NotBlank @Size(max = 64) String displayName,
        @NotBlank @Size(max = 200) String speechBubbleText,
        @NotBlank String descriptionLine1,
        @NotBlank String descriptionLine2,
        @NotBlank String descriptionLine3,
        @NotBlank @Size(max = 500) String imageUrl,
        @NotEmpty @Size(max = 10) List<@NotBlank @Size(max = 30) String> tags
) {
}
