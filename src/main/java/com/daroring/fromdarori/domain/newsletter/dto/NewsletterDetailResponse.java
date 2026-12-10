package com.daroring.fromdarori.domain.newsletter.dto;

import com.daroring.fromdarori.domain.story.dto.PublishedStoryContent;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.ALWAYS)
public record NewsletterDetailResponse(
        UUID newsletterId, int issueYear, int issueMonth, String title, String summary, boolean isLatest,
        List<Section> sections, Quiz quiz
) {
    public record Section(String title, List<Story> stories) {
    }

    @JsonInclude(JsonInclude.Include.ALWAYS)
    public record Story(
            UUID publishedStoryId, String title, String body, String actionUrl, String applicationDeadline,
            List<PublishedStoryContent.Image> images
    ) {
        public static Story from(UUID publishedStoryId, PublishedStoryContent content) {
            return new Story(publishedStoryId, content.title(), content.body(), content.actionUrl(),
                    content.applicationDeadline(), content.images());
        }
    }

    public record Quiz(String question, List<String> choices) {
    }
}
