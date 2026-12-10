package com.daroring.fromdarori.domain.analytics;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
public class StoryAnalyticsController {

    private final JdbcClient jdbc;

    @PostMapping("/api/v1/story-analytics/events")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void collect(@Valid @RequestBody Batch batch) {
        for (Event event : batch.events()) {
            if (!event.isValid()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "소식 분석 이벤트가 올바르지 않습니다.");
            }
            jdbc.sql("""
                    INSERT INTO story_analytics_event
                        (id, visit_id, published_story_id, surface, target, event_type, duration_ms)
                    SELECT :id, :visit, ns.id, :surface, :target, :type, :duration
                    FROM newsletter_story ns
                    JOIN newsletter n ON n.id = ns.newsletter_id
                    WHERE ns.id = :story AND n.status = 'PUBLISHED' AND n.published_at IS NOT NULL
                    ON CONFLICT (id) DO NOTHING
                    """)
                    .param("id", event.id())
                    .param("visit", batch.visitId())
                    .param("story", event.publishedStoryId())
                    .param("surface", event.surface().name())
                    .param("target", event.target().name())
                    .param("type", event.type().name())
                    .param("duration", event.durationMs())
                    .update();
        }
    }

    public record Batch(@NotNull UUID visitId, @NotEmpty @Size(max = 32) List<@NotNull @Valid Event> events) {
    }

    public record Event(@NotNull UUID id, @NotNull UUID publishedStoryId, @NotNull Surface surface,
                        @NotNull Target target, @NotNull EventType type, int durationMs) {
        boolean isValid() {
            if ((surface == Surface.HOME || surface == Surface.CATEGORY_LIST) != (target == Target.CARD)) {
                return false;
            }
            return switch (type) {
                case IMPRESSION -> durationMs == 0;
                case CLICK -> target != Target.BODY && durationMs == 0;
                case BODY_END -> target == Target.BODY && durationMs == 0;
                case ACTIVE_TIME -> target == Target.BODY && durationMs > 0 && durationMs <= 15000;
            };
        }
    }

    public enum Surface { HOME, CATEGORY_LIST, NEWSLETTER, STORY_DETAIL }

    public enum Target { CARD, BODY, LINK }

    public enum EventType { IMPRESSION, CLICK, BODY_END, ACTIVE_TIME }
}
