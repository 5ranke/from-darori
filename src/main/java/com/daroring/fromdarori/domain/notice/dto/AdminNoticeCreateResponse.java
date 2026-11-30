package com.daroring.fromdarori.domain.notice.dto;

import com.daroring.fromdarori.domain.notice.entity.Notice;
import com.daroring.fromdarori.domain.notice.entity.NoticeCategory;

import java.time.OffsetDateTime;
import java.util.UUID;

public record AdminNoticeCreateResponse(
        UUID noticeId,
        String title,
        NoticeCategory category,
        String categoryName,
        String body,
        Boolean isPinned,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static AdminNoticeCreateResponse from(Notice notice) {
        return new AdminNoticeCreateResponse(
                notice.getId(),
                notice.getTitle(),
                notice.getCategory(),
                notice.getCategory().getCategoryName(),
                notice.getBody(),
                notice.getIsPinned(),
                notice.getCreatedAt(),
                notice.getUpdatedAt()
        );
    }
}
