package com.daroring.fromdarori.domain.notice.service;

import com.daroring.fromdarori.domain.admin.repository.AdminUserRepository;
import com.daroring.fromdarori.domain.notice.dto.AdminNoticeCreateRequest;
import com.daroring.fromdarori.domain.notice.dto.AdminNoticeCreateResponse;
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
    public AdminNoticeCreateResponse create(AdminNoticeCreateRequest request, UUID adminId) {
        var admin = adminUserRepository.findById(adminId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ADMIN4041", "운영자를 찾을 수 없습니다."));

        Notice notice = adminNoticeRepository.save(Notice.create(
                request.title(), request.category(),
                request.body(),request.isPinned(),admin));

        return AdminNoticeCreateResponse.from(notice);
    }
}
