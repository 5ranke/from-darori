package com.daroring.fromdarori.domain.notice.controller;

import com.daroring.fromdarori.domain.notice.dto.AdminNoticeCreateRequest;
import com.daroring.fromdarori.domain.notice.dto.AdminNoticeDeleteResponse;
import com.daroring.fromdarori.domain.notice.dto.AdminNoticeResponse;
import com.daroring.fromdarori.domain.notice.dto.AdminNoticeUpdateRequest;
import com.daroring.fromdarori.domain.notice.service.AdminNoticeService;
import com.daroring.fromdarori.domain.story.exception.ApiException;
import com.daroring.fromdarori.global.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/notices")
public class AdminNoticeController {
    private final AdminNoticeService adminNoticeService;

    private static UUID parseNoticeId(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "STORY4001", "storyId는 올바른 UUID 형식이어야 합니다.");
        }
    }

    // 공지 등록
    // POST /api/v1/admin/notices
    @PostMapping
    public ResponseEntity<ApiResponse<AdminNoticeResponse>> create(
            @RequestBody @Valid AdminNoticeCreateRequest request,
            @AuthenticationPrincipal Jwt jwt
            ) {
        AdminNoticeResponse response = adminNoticeService.create(request, UUID.fromString(jwt.getSubject()));
        return ResponseEntity.status(201)
                .body(ApiResponse.created("공지사항 등록에 성공했습니다.", response));
    }

    // 공지 수정·고정·고정 해제
    // PATCH /api/v1/admin/notices/{noticeId}
    @PatchMapping("/{noticeId}")
    public ResponseEntity<ApiResponse<AdminNoticeResponse>> update(
            @PathVariable String noticeId,
            @RequestBody @Valid AdminNoticeUpdateRequest request
            ) {
        AdminNoticeResponse response = adminNoticeService.update(request, parseNoticeId(noticeId));
        return ResponseEntity.status(200)
                .body(ApiResponse.success("공지사항 수정에 성공했습니다.", response));
    }

    // 공지 삭제
    // DELETE /api/v1/admin/notices/{noticeId}
    @DeleteMapping("/{noticeId}")
    public ResponseEntity<ApiResponse<AdminNoticeDeleteResponse>> delete(
            @PathVariable String noticeId
    ) {
        AdminNoticeDeleteResponse response = adminNoticeService.delete(parseNoticeId(noticeId));
        return ResponseEntity.ok(ApiResponse.success("공지사항 삭제에 성공했습니다.", response));
    }
}
