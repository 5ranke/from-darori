package com.daroring.fromdarori.domain.notice.dto;

import com.daroring.fromdarori.domain.notice.entity.NoticeCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AdminNoticeCreateRequest(
        @NotNull
        @Size(max = 80)
        String title,

        @NotNull
        NoticeCategory category,

        @NotNull
        @NotBlank
        String body,

        Boolean isPinned
) {
}
