package com.daroring.fromdarori.domain.notice.service;

import com.daroring.fromdarori.domain.notice.dto.NoticeInfoResponse;
import com.daroring.fromdarori.domain.notice.dto.NoticeItemResponse;
import com.daroring.fromdarori.domain.notice.dto.NoticeResponse;
import com.daroring.fromdarori.domain.notice.entity.Notice;
import com.daroring.fromdarori.domain.notice.entity.NoticeCategory;
import com.daroring.fromdarori.domain.notice.repository.NoticeRepository;
import com.daroring.fromdarori.domain.story.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NoticeService {
    private final NoticeRepository noticeRepository;

    @Transactional(readOnly = true)
    public NoticeInfoResponse getNotices(
            NoticeCategory category,
            String keyword,
            int page,
            int size
    ) {
        String normalizedKeyword = (keyword == null || keyword.isBlank()
                ? null
                : keyword.trim());

        Sort sort = Sort.by(
                Sort.Order.desc("isPinned"),
                Sort.Order.desc("createdAt"),
                Sort.Order.desc("id")
        );
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Notice> noticePage = (normalizedKeyword == null)
                ? noticeRepository.findAllByCategory(category, pageable)
                : noticeRepository.searchByKeyword(category,normalizedKeyword, pageable);
        return new NoticeInfoResponse(
                noticePage.getContent().stream()
                        .map(NoticeItemResponse::from)
                        .toList(),
                noticePage.getNumber(),
                noticePage.getSize(),
                Math.toIntExact(noticePage.getTotalElements()),
                noticePage.getTotalPages(),
                noticePage.hasNext()
        );
    }

    @Transactional(readOnly = true)
    public NoticeResponse getNotice(UUID noticeId) {
        Notice notice = noticeRepository.findById(noticeId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOTICE4041", "공지사항을 찾을 수 없습니다."));

        return NoticeResponse.from(notice);
    }
}
