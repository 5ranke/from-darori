package com.daroring.fromdarori.domain.notice.service;

import com.daroring.fromdarori.domain.notice.dto.NoticeResponse;
import com.daroring.fromdarori.domain.notice.entity.Notice;
import com.daroring.fromdarori.domain.notice.repository.NoticeRepository;
import com.daroring.fromdarori.domain.story.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NoticeService {
    private final NoticeRepository noticeRepository;

    @Transactional(readOnly = true)
    public NoticeResponse getNotice(UUID noticeId) {
        Notice notice = noticeRepository.findById(noticeId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOTICE4041", "공지사항을 찾을 수 없습니다."));

        return NoticeResponse.from(notice);
    }
}
