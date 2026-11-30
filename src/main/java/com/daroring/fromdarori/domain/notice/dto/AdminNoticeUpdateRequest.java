package com.daroring.fromdarori.domain.notice.dto;

import com.daroring.fromdarori.domain.notice.entity.NoticeCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AdminNoticeUpdateRequest(
        @Size(max = 80)
        @Pattern(regexp = ".*\\S.*", message = "제목은 공백일 수 없습니다.")
        String title,
        NoticeCategory category,
        @Pattern(regexp = ".*\\S.*", message = "본문은 공백일 수 없습니다.")
        String body,
        Boolean isPinned
) {
}
