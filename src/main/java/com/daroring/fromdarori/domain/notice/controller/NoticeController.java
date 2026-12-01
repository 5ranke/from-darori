package com.daroring.fromdarori.domain.notice.controller;

import com.daroring.fromdarori.domain.notice.dto.NoticeInfoResponse;
import com.daroring.fromdarori.domain.notice.dto.NoticeResponse;
import com.daroring.fromdarori.domain.notice.entity.NoticeCategory;
import com.daroring.fromdarori.domain.notice.service.NoticeService;
import com.daroring.fromdarori.domain.story.exception.ApiException;
import com.daroring.fromdarori.global.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "공지사항")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/notices")
public class NoticeController {
    private final NoticeService noticeService;

    private static int parseIntOrDefault(String value, int defaultValue, String parameterName) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "NOTICE_QUERY4002",parameterName + "은(는) 정수여야 합니다.");
        }
    }

    private static <E extends Enum<E>> E parseEnumOrNull(String value, Class<E> enumType, String parameterName) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Enum.valueOf(enumType, value.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "NOTICE_QUERY4003",parameterName + " 값이 올바르지 않습니다.");
        }
    }

    private static UUID parseNoticeId(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "NOTICE4001", "noticeId는 올바른 UUID 형식이어야 합니다.");
        }
    }

    // 공지 목록 조회
    // GET /api/v1/notices
    @Operation(summary = "공지 목록 조회")
    @GetMapping
    public ResponseEntity<ApiResponse<NoticeInfoResponse>> getNotices(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String page,
            @RequestParam(required = false) String size
    ) {
        int pageValue = parseIntOrDefault(page, 0, "page");
        int sizeValue = parseIntOrDefault(size, 6, "size");
        if (pageValue < 0 || sizeValue < 1) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "NOTICE_QUERY4001", "page는 0 이상, size는 1 이상이어야 합니다.");
        }

        NoticeInfoResponse response = noticeService.getNotices(
                parseEnumOrNull(category, NoticeCategory.class, "category"),
                keyword,
                pageValue,
                sizeValue
        );
        return ResponseEntity.ok(ApiResponse.success("공지사항 목록 조회에 성공했습니다.", response));
    }

    // 공지 상세 조회
    // GET /api/v1/notices/{noticeId}
    @Operation(summary = "공지 상세 조회")
    @GetMapping("/{noticeId}")
    public ResponseEntity<ApiResponse<NoticeResponse>> getNotice(
            @PathVariable String noticeId
    ) {
        NoticeResponse response = noticeService.getNotice(parseNoticeId(noticeId));
        return ResponseEntity.ok(ApiResponse.success("공지사항 상세 조회에 성공했습니다.", response));
    }
}
