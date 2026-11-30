package com.daroring.fromdarori.domain.newsletter.mail;

import com.daroring.fromdarori.domain.newsletter.mail.NewsletterEmailRenderer.DeliveryLinks;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class NewsletterQuizLinks {

    private final SecretKey key;
    private final URI page;

    public NewsletterQuizLinks(SecretKey jwtSecretKey,
                               @Value("${darori.newsletter.site-url:https://from-darori.com/}") String siteUrl) {
        this.key = jwtSecretKey;
        this.page = URI.create(siteUrl).resolve("/visitor/newsletter-quiz.html");
    }

    public DeliveryLinks forDelivery(UUID deliveryId) {
        return new DeliveryLinks(null, null, List.of(link(deliveryId, 0), link(deliveryId, 1)));
    }

    public Optional<Selection> verify(String token) {
        // UUID (36), dot, choice (1), dot, unpadded SHA-256 HMAC (43).
        if (token == null || token.length() != 82 || token.charAt(36) != '.' || token.charAt(38) != '.') {
            return Optional.empty();
        }
        String payload = token.substring(0, 38);
        char choice = token.charAt(37);
        if (choice != '0' && choice != '1') return Optional.empty();
        try {
            UUID deliveryId = UUID.fromString(token.substring(0, 36));
            byte[] signature = Base64.getUrlDecoder().decode(token.substring(39));
            if (!MessageDigest.isEqual(sign(payload), signature)) return Optional.empty();
            return Optional.of(new Selection(deliveryId, choice - '0'));
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }
    }

    private String link(UUID deliveryId, int choice) {
        String payload = deliveryId + "." + choice;
        String signature = Base64.getUrlEncoder().withoutPadding().encodeToString(sign(payload));
        return page + "#" + payload + "." + signature;
    }

    private byte[] sign(String payload) {
        try {
            var mac = Mac.getInstance("HmacSHA256");
            mac.init(key);
            return mac.doFinal(("darori:newsletter-quiz:v1:" + payload).getBytes(StandardCharsets.US_ASCII));
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Could not sign newsletter quiz link", exception);
        }
    }

    public record Selection(UUID deliveryId, int choiceIndex) {
    }
}
