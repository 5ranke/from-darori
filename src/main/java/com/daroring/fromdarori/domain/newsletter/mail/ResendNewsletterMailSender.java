package com.daroring.fromdarori.domain.newsletter.mail;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
@ConditionalOnProperty(name = "darori.newsletter.provider", havingValue = "resend")
final class ResendNewsletterMailSender implements NewsletterMailSender {

    private static final String FROM = "From. 다로리 <newsletter@from-darori.com>";
    private final RestClient client;
    private final ObjectMapper mapper;

    @Autowired
    ResendNewsletterMailSender(@Value("${RESEND_API_KEY:}") String apiKey, ObjectMapper mapper) {
        this(buildClient(apiKey), mapper);
    }

    ResendNewsletterMailSender(RestClient client, ObjectMapper mapper) {
        this.client = client;
        this.mapper = mapper;
    }

    private static RestClient buildClient(String apiKey) {
        Assert.hasText(apiKey, "RESEND_API_KEY is required when the newsletter provider is Resend");
        var httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        var factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofSeconds(25));
        return RestClient.builder()
                .baseUrl("https://api.resend.com")
                .requestFactory(factory)
                .defaultHeaders(headers -> headers.setBearerAuth(apiKey.strip()))
                .build();
    }

    @Override
    public String send(UUID deliveryId, String recipient, NewsletterMailContent content) throws SendFailure {
        var attachments = content.inlineImages().stream().map(image -> Map.of(
                "filename", image.contentId().equals("darori-logo") ? "darori-logo.png" : image.contentId(),
                "content_id", image.contentId(),
                "content_type", image.contentType(),
                "content", Base64.getEncoder().encodeToString(image.bytes())
        )).toList();
        var request = Map.of(
                "from", FROM,
                "to", List.of(recipient),
                "subject", content.subject(),
                "html", content.htmlBody(),
                "text", content.textBody(),
                "attachments", attachments,
                "tags", List.of(Map.of("name", "delivery_id", "value", deliveryId.toString()))
        );

        try {
            var response = client.post()
                    .uri("/emails")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Idempotency-Key", "newsletter/" + deliveryId)
                    .body(request)
                    .retrieve()
                    .body(JsonNode.class);
            String messageId = response == null ? null : response.path("id").asString(null);
            if (!StringUtils.hasText(messageId)) {
                throw new SendFailure(FailureKind.UNKNOWN, "Resend response did not include a message ID");
            }
            return messageId;
        } catch (RestClientResponseException exception) {
            throw classifyFailure(exception);
        } catch (RestClientException exception) {
            throw new SendFailure(FailureKind.UNKNOWN, "Resend request acceptance could not be confirmed");
        }
    }

    private SendFailure classifyFailure(RestClientResponseException exception) {
        int status = exception.getStatusCode().value();
        String code = errorCode(exception);
        String reason = "Resend returned HTTP " + status;
        if (status == 429) {
            return switch (code) {
                case "daily_quota_exceeded", "monthly_quota_exceeded" ->
                        new SendFailure(FailureKind.PERMANENT, reason + " (" + code + ")");
                default -> new SendFailure(FailureKind.RETRYABLE, reason);
            };
        }
        if (status == 409 && "concurrent_idempotent_requests".equals(code)) {
            return new SendFailure(FailureKind.RETRYABLE, reason);
        }
        if (status >= 400 && status < 500 && status != 408 && status != 409) {
            return new SendFailure(FailureKind.PERMANENT, reason);
        }
        return new SendFailure(FailureKind.UNKNOWN, reason);
    }

    private String errorCode(RestClientResponseException exception) {
        try {
            return mapper.readTree(exception.getResponseBodyAsByteArray()).path("name").asString("");
        } catch (JacksonException ignored) {
            return "";
        }
    }
}
