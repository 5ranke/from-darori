package com.daroring.fromdarori.domain.newsletter.service;

import com.daroring.fromdarori.domain.newsletter.entity.NewsletterStatus;
import com.daroring.fromdarori.domain.newsletter.repository.NewsletterDeliveryRepository;
import com.daroring.fromdarori.domain.newsletter.repository.NewsletterRepository;
import com.daroring.fromdarori.domain.story.exception.ApiException;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class NewsletterDispatchPreparationService {

    private final NewsletterRepository newsletters;
    private final NewsletterDeliveryRepository deliveries;

    @Transactional
    public void prepare(UUID newsletterId, OffsetDateTime now) {
        var newsletter = newsletters.findByIdForUpdate(newsletterId).orElse(null);
        if (newsletter == null || !newsletter.startSendingIfDue(now)) {
            return;
        }

        enqueueDeliveries(newsletterId);
    }

    @Transactional
    public NewsletterStatus sendNow(UUID newsletterId) {
        var newsletter = newsletters.findByIdForUpdate(newsletterId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NEWSLETTER4041", "뉴스레터를 찾을 수 없습니다."));
        if (!newsletter.startSendingNow()) {
            throw new ApiException(HttpStatus.CONFLICT, "NEWSLETTER4095", "저장 상태인 뉴스레터만 바로 보낼 수 있습니다.");
        }

        enqueueDeliveries(newsletterId);
        return newsletter.getStatus();
    }

    private void enqueueDeliveries(UUID newsletterId) {
        int count = deliveries.enqueueActiveSubscribers(newsletterId);
        log.debug("Prepared {} delivery jobs for newsletter {}", count, newsletterId);
    }
}
