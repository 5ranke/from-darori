package com.daroring.fromdarori.domain.newsletter.service;

import com.daroring.fromdarori.domain.newsletter.entity.NewsletterDelivery;
import com.daroring.fromdarori.domain.newsletter.mail.NewsletterQuizLinks;
import com.daroring.fromdarori.domain.newsletter.repository.NewsletterDeliveryRepository;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class NewsletterEmailQuizService {

    private final NewsletterQuizLinks links;
    private final NewsletterDeliveryRepository deliveries;
    private final ObjectMapper mapper;

    @Transactional(readOnly = true)
    public QuizView preview(String token) {
        var selection = links.verify(token).orElseThrow(NewsletterEmailQuizService::unavailable);
        var delivery = deliveries.findById(selection.deliveryId())
                .orElseThrow(NewsletterEmailQuizService::unavailable);
        var quiz = quizFor(delivery);
        return view(delivery, quiz, selection.choiceIndex());
    }

    @Transactional
    public QuizView submit(String token) {
        var selection = links.verify(token).orElseThrow(NewsletterEmailQuizService::unavailable);
        var delivery = deliveries.findForUpdate(selection.deliveryId())
                .orElseThrow(NewsletterEmailQuizService::unavailable);
        var quiz = quizFor(delivery);
        int choice = selection.choiceIndex();
        delivery.recordQuizAnswer(choice, choice == quiz.answer(), OffsetDateTime.now(ZoneOffset.UTC));
        return view(delivery, quiz, choice);
    }

    private Quiz quizFor(NewsletterDelivery delivery) {
        if (delivery.getAcceptedAt() == null) throw unavailable();
        var snapshot = mapper.readTree(delivery.getNewsletter().getQuizContent());
        var options = snapshot.path("options");
        String question = snapshot.path("question").asString("");
        int answer = snapshot.path("answer").asInt(-1);
        if (question.isBlank() || !options.isArray() || options.size() != 2
                || !snapshot.path("answer").isIntegralNumber() || !snapshot.path("answer").canConvertToInt()
                || answer < 0 || answer > 1) {
            throw unavailable();
        }
        String first = options.get(0).asString("");
        String second = options.get(1).asString("");
        if (first.isBlank() || second.isBlank()) throw unavailable();
        return new Quiz(question, first, second, answer);
    }

    private QuizView view(NewsletterDelivery delivery, Quiz quiz, int proposedChoice) {
        Integer recordedChoice = delivery.getQuizChoiceIndex();
        int choice = recordedChoice == null ? proposedChoice : recordedChoice;
        return new QuizView(delivery.getNewsletter().getTitle(), quiz.question(),
                choice == 0 ? quiz.first() : quiz.second(), delivery.getQuizCorrect());
    }

    private static ResponseStatusException unavailable() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "사용할 수 없는 퀴즈 링크입니다.");
    }

    private record Quiz(String question, String first, String second, int answer) {
    }

    public record QuizView(String newsletterTitle, String question, String choice, Boolean correct) {
    }
}
