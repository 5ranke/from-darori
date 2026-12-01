package com.daroring.fromdarori.domain.admin.controller;

import com.daroring.fromdarori.domain.admin.dto.AdminLoginRequest;
import com.daroring.fromdarori.domain.admin.dto.AdminLoginResponse;
import com.daroring.fromdarori.domain.admin.dto.AdminRefreshResponse;
import com.daroring.fromdarori.domain.admin.dto.AdminMeResponse;
import com.daroring.fromdarori.domain.admin.service.AdminAuthService;
import com.daroring.fromdarori.global.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import java.util.UUID;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "운영자 계정·대시보드")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/auth")
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    // 운영자 로그인
    // POST /api/v1/admin/auth/login
    @Operation(summary = "운영자 로그인")
    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<AdminLoginResponse>> login(@Valid @RequestBody AdminLoginRequest request) {
        var result = adminAuthService.login(request);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, result.refreshCookie().toString())
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(ApiResponse.success("로그인에 성공했습니다.", result.response()));
    }

    // Access Token 재발급
    // POST /api/v1/admin/auth/refresh
    @Operation(summary = "Access Token 재발급")
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AdminRefreshResponse>> refresh(
            @CookieValue(name = "refreshToken", required = false) String refreshToken) {
        var result = adminAuthService.refresh(refreshToken);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, result.refreshCookie().toString())
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(ApiResponse.success("Access Token이 재발급되었습니다.", result.response()));
    }

    // 로그인한 운영자 조회
    // GET /api/v1/admin/auth/me
    @Operation(summary = "로그인한 운영자 조회")
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<AdminMeResponse>> me(@AuthenticationPrincipal Jwt jwt) {
        var response = adminAuthService.me(UUID.fromString(jwt.getSubject()));
        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(ApiResponse.success("운영자 정보를 조회했습니다.", response));
    }

    // 운영자 로그아웃
    // POST /api/v1/admin/auth/logout
    @Operation(summary = "운영자 로그아웃")
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @CookieValue(name = "refreshToken", required = false) String refreshToken) {
        var cookie = adminAuthService.logout(refreshToken);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(ApiResponse.success("로그아웃되었습니다.", null));
    }
}
