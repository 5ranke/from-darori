package com.daroring.fromdarori.domain.notice.service;

import com.daroring.fromdarori.domain.admin.repository.AdminUserRepository;
import com.daroring.fromdarori.domain.notice.dto.AdminNoticeCreateRequest;
import com.daroring.fromdarori.domain.notice.dto.AdminNoticeDeleteResponse;
import com.daroring.fromdarori.domain.notice.dto.AdminNoticeResponse;
import com.daroring.fromdarori.domain.notice.dto.AdminNoticeUpdateRequest;
import com.daroring.fromdarori.domain.notice.entity.Notice;
import com.daroring.fromdarori.domain.notice.repository.AdminNoticeRepository;
import com.daroring.fromdarori.domain.story.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminNoticeService {
    private final AdminNoticeRepository adminNoticeRepository;
    private final AdminUserRepository adminUserRepository;

    @Transactional
    public AdminNoticeResponse create(AdminNoticeCreateRequest request, UUID adminId) {
        var admin = adminUserRepository.findById(adminId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ADMIN4041", "운영자를 찾을 수 없습니다."));

        Notice notice = adminNoticeRepository.save(Notice.create(
                request.title(), request.category(),
                request.body(),request.isPinned(),admin));

        return AdminNoticeResponse.from(notice);
    }

    @Transactional
    public AdminNoticeResponse update(AdminNoticeUpdateRequest request,UUID noticeId) {
        if (request.title() == null
                && request.category() == null
                && request.body() == null
                && request.isPinned() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "NOTICE4001", "수정할 내용이 없습니다.");
        }

        Notice notice = adminNoticeRepository.findById(noticeId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOTICE4041", "공지사항을 찾을 수 없습니다."));

        notice.update(request.title(), request.category(), request.body(), request.isPinned());

        return AdminNoticeResponse.from(notice);
    }

    @Transactional
    public AdminNoticeDeleteResponse delete(UUID noticeId) {
        Notice notice = adminNoticeRepository.findById(noticeId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOTICE4041", "공지사항을 찾을 수 없습니다."));
        adminNoticeRepository.delete(notice);
        return new AdminNoticeDeleteResponse(notice.getId());
    }
}
