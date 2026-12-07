package com.daroring.fromdarori.domain.newsletter.controller;

import com.daroring.fromdarori.domain.newsletter.dto.AdminNewsletterDetailResponse;
import com.daroring.fromdarori.domain.newsletter.dto.AdminNewsletterListResponse;
import com.daroring.fromdarori.domain.newsletter.dto.NewsletterGenerateRequest;
import com.daroring.fromdarori.domain.newsletter.dto.NewsletterGenerateResponse;
import com.daroring.fromdarori.domain.newsletter.dto.NewsletterReservationResponse;
import com.daroring.fromdarori.domain.newsletter.dto.NewsletterSaveRequest;
import com.daroring.fromdarori.domain.newsletter.dto.NewsletterSaveResponse;
import com.daroring.fromdarori.domain.newsletter.entity.NewsletterStatus;
import com.daroring.fromdarori.domain.newsletter.mail.NewsletterEmailRenderer;
import com.daroring.fromdarori.domain.newsletter.mail.NewsletterMailDraft;
import com.daroring.fromdarori.domain.newsletter.service.AdminNewsletterDetailService;
import com.daroring.fromdarori.domain.newsletter.service.AdminNewsletterListService;
import com.daroring.fromdarori.domain.newsletter.service.NewsletterDispatchPreparationService;
import com.daroring.fromdarori.domain.newsletter.service.NewsletterGenerationService;
import com.daroring.fromdarori.domain.newsletter.service.NewsletterReservationService;
import com.daroring.fromdarori.domain.newsletter.service.NewsletterSaveService;
import com.daroring.fromdarori.global.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@Tag(name = "뉴스레터 제작·발행 예약")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/newsletters")
public class AdminNewsletterController {

    private final NewsletterGenerationService generationService;
    private final NewsletterEmailRenderer emailRenderer;
    private final NewsletterSaveService saveService;
    private final AdminNewsletterListService listService;
    private final AdminNewsletterDetailService detailService;
    private final NewsletterReservationService reservationService;
    private final NewsletterDispatchPreparationService dispatchPreparationService;

    @Operation(summary = "AI 초안·퀴즈 생성")
    @PostMapping("/generate")
    public ApiResponse<NewsletterGenerateResponse> generate(@RequestBody(required = false) NewsletterGenerateRequest request) {
        return ApiResponse.success("뉴스레터가 생성되었습니다.", generationService.generate(request));
    }

    @Operation(summary = "뉴스레터 이메일 미리보기")
    @PostMapping("/preview")
    public ApiResponse<EmailPreview> preview(@RequestBody NewsletterMailDraft draft) {
        if (draft.title() == null || draft.title().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "뉴스레터 제목을 입력해 주세요.");
        }
        return ApiResponse.success("이메일 미리보기를 만들었습니다.", new EmailPreview(emailRenderer.renderPreview(draft)));
    }

    public record EmailPreview(String html) {
    }

    @Operation(summary = "뉴스레터 저장")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<NewsletterSaveResponse> save(
            @RequestBody(required = false) NewsletterSaveRequest request, @AuthenticationPrincipal Jwt principal
    ) {
        return ApiResponse.created("뉴스레터가 저장되었습니다.", saveService.save(request, UUID.fromString(principal.getSubject())));
    }

    @Operation(summary = "저장된 뉴스레터 목록 조회")
    @GetMapping
    public ApiResponse<AdminNewsletterListResponse> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String page,
            @RequestParam(required = false) String size
    ) {
        return ApiResponse.success("뉴스레터 목록을 조회했습니다.", listService.list(status, page, size));
    }

    @Operation(summary = "저장된 뉴스레터 상세 조회")
    @GetMapping("/{newsletterId}")
    public ApiResponse<AdminNewsletterDetailResponse> getDetail(@PathVariable UUID newsletterId) {
        return ApiResponse.success("뉴스레터 상세 정보를 조회했습니다.", detailService.getDetail(newsletterId));
    }

    @Operation(summary = "뉴스레터 저장 취소")
    @DeleteMapping("/{newsletterId}")
    public ApiResponse<NewsletterWithdrawal> withdraw(@PathVariable UUID newsletterId) {
        return ApiResponse.success("뉴스레터 저장이 취소되었습니다.", new NewsletterWithdrawal(saveService.withdraw(newsletterId)));
    }

    public record NewsletterWithdrawal(UUID newsletterId) {
    }

    @Operation(summary = "선택한 뉴스레터 바로 보내기")
    @PostMapping("/{newsletterId}/send-now")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ApiResponse<NewsletterDispatch> sendNow(@PathVariable UUID newsletterId) {
        NewsletterStatus status = dispatchPreparationService.sendNow(newsletterId);
        return ApiResponse.success("뉴스레터 발송 요청이 접수되었습니다.", new NewsletterDispatch(newsletterId, status));
    }

    public record NewsletterDispatch(UUID newsletterId, NewsletterStatus status) {
    }

    @Operation(summary = "선택한 뉴스레터 예약")
    @PatchMapping("/{newsletterId}/reservation")
    public ApiResponse<NewsletterReservationResponse> reserve(@PathVariable UUID newsletterId) {
        return ApiResponse.success("뉴스레터 발행이 예약되었습니다.", reservationService.reserve(newsletterId));
    }

    @Operation(summary = "뉴스레터 예약 취소")
    @DeleteMapping("/{newsletterId}/reservation")
    public ApiResponse<NewsletterReservationResponse> cancelReservation(@PathVariable UUID newsletterId) {
        return ApiResponse.success("뉴스레터 발행 예약이 취소되었습니다.", reservationService.cancel(newsletterId));
    }
}
