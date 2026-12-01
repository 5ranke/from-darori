package com.daroring.fromdarori.domain.home.controller;

import com.daroring.fromdarori.domain.home.dto.HomeResponse;
import com.daroring.fromdarori.domain.home.service.HomeService;
import com.daroring.fromdarori.global.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "홈·지난 편지·수록 소식")
@RestController
@RequestMapping("/api/v1/home")
@RequiredArgsConstructor
public class HomeController {

    private final HomeService homeService;

    @Operation(summary = "홈 데이터 조회")
    @GetMapping
    public ApiResponse<HomeResponse> getHome() {
        return ApiResponse.success("홈 화면 조회에 성공했습니다.", homeService.getHome());
    }
}
