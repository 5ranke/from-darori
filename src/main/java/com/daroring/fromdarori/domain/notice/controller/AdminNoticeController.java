package com.daroring.fromdarori.domain.notice.controller;

import com.daroring.fromdarori.domain.notice.dto.AdminNoticeCreateRequest;
import com.daroring.fromdarori.domain.notice.dto.AdminNoticeCreateResponse;
import com.daroring.fromdarori.domain.notice.service.AdminNoticeService;
import com.daroring.fromdarori.global.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/notices")
public class AdminNoticeController {
    private final AdminNoticeService adminNoticeService;

    // 공지 등록
    // POST /api/v1/admin/notices
    @PostMapping
    public ResponseEntity<ApiResponse<AdminNoticeCreateResponse>> create(
            @RequestBody @Valid AdminNoticeCreateRequest request,
            @AuthenticationPrincipal Jwt jwt
            ) {
        AdminNoticeCreateResponse response = adminNoticeService.create(request, UUID.fromString(jwt.getSubject()));
        return ResponseEntity.status(201)
                .body(ApiResponse.created("공지사항 등록에 성공했습니다.", response));
    }

    // 공지 수정·고정·고정 해제
    // PATCH /api/v1/admin/notices/{noticeId}

    // 공지 삭제
    // DELETE /api/v1/admin/notices/{noticeId}
}
