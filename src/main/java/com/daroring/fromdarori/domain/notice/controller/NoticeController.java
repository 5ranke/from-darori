package com.daroring.fromdarori.domain.notice.controller;

import com.daroring.fromdarori.domain.notice.dto.NoticeResponse;
import com.daroring.fromdarori.domain.notice.service.NoticeService;
import com.daroring.fromdarori.domain.story.exception.ApiException;
import com.daroring.fromdarori.global.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/notices")
public class NoticeController {
    private final NoticeService noticeService;

    private static UUID parseNoticeId(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "STORY4001", "storyId는 올바른 UUID 형식이어야 합니다.");
        }
    }

    // 공지 목록 조회
    // GET /api/v1/notices

    // 공지 상세 조회
    // GET /api/v1/notices/{noticeId}
    @GetMapping("/{noticeId}")
    public ResponseEntity<ApiResponse<NoticeResponse>> getNotice(
            @PathVariable String noticeId
    ) {
        NoticeResponse response = noticeService.getNotice(parseNoticeId(noticeId));
        return ResponseEntity.ok(ApiResponse.success("공지사항 상세 조회에 성공했습니다.", response));
    }
}
