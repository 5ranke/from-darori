package com.daroring.fromdarori.domain.newsletter.controller;

import com.daroring.fromdarori.domain.newsletter.service.NewsletterEmailQuizService;
import com.daroring.fromdarori.domain.newsletter.service.NewsletterEmailQuizService.QuizView;
import com.daroring.fromdarori.global.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "뉴스레터 퀴즈")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/newsletter-quiz")
public class NewsletterEmailQuizController {

    private final NewsletterEmailQuizService quiz;

    @Operation(summary = "이메일 퀴즈 미리보기")
    @PostMapping("/preview")
    public ResponseEntity<ApiResponse<QuizView>> preview(@Valid @RequestBody QuizToken request) {
        return response(quiz.preview(request.token()));
    }

    @Operation(summary = "이메일 퀴즈 정답 제출")
    @PostMapping("/answer")
    public ResponseEntity<ApiResponse<QuizView>> answer(@Valid @RequestBody QuizToken request) {
        return response(quiz.submit(request.token()));
    }

    private static ResponseEntity<ApiResponse<QuizView>> response(QuizView view) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(ApiResponse.success("뉴스레터 퀴즈를 확인했습니다.", view));
    }

    public record QuizToken(@NotBlank @Size(max = 82) String token) {
    }
}
