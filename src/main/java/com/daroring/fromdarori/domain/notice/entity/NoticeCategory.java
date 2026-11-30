package com.daroring.fromdarori.domain.notice.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum NoticeCategory {
    GUIDE("안내"),
    NEWS("소식"),
    PROGRAM("프로그램"),
    CLOSED("마감");

    private final String categoryName;
}
