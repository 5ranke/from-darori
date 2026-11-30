package com.daroring.fromdarori.domain.subscriber.dto;

import com.daroring.fromdarori.domain.subscriber.entity.Subscriber;

import java.time.OffsetDateTime;
import java.util.UUID;

public record SubscriberItemResponse(
        UUID subscriberId,
        String name,
        String email,
        OffsetDateTime createdAt,
        long newsletterQuizCorrectCount
) {
    public static SubscriberItemResponse from(Subscriber subscriber, long newsletterQuizCorrectCount) {
        return new SubscriberItemResponse(
                subscriber.getId(),
                subscriber.getName(),
                subscriber.getEmail(),
                subscriber.getCreatedAt(),
                newsletterQuizCorrectCount
        );
    }
}
