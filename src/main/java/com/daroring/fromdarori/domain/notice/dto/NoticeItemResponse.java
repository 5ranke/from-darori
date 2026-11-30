package com.daroring.fromdarori.domain.notice.dto;

import com.daroring.fromdarori.domain.notice.entity.Notice;
import com.daroring.fromdarori.domain.notice.entity.NoticeCategory;

import java.time.OffsetDateTime;
import java.util.UUID;

public record NoticeItemResponse(
        UUID noticeId,
        String title,
        NoticeCategory category,
        String categoryName,
        Boolean isPinned,
        OffsetDateTime createdAt
) {
    public static NoticeItemResponse from(Notice notice) {
        return new NoticeItemResponse(
                notice.getId(),
                notice.getTitle(),
                notice.getCategory(),
                notice.getCategory().getCategoryName(),
                notice.getIsPinned(),
                notice.getCreatedAt()
        );
    }
}
