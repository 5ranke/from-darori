package com.daroring.fromdarori.domain.notice.dto;

import java.util.List;

public record NoticeInfoResponse(
        List<NoticeItemResponse> notices,
        Integer page,
        Integer size,
        Integer totalElements,
        Integer totalPages,
        Boolean hasNext
) {
}
