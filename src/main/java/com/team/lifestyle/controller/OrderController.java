package com.team.lifestyle.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.team.lifestyle.dto.CustomOAuth2User;
import com.team.lifestyle.dto.OrderSummaryDto;
import com.team.lifestyle.dto.PageResponseDto;
import com.team.lifestyle.service.OrderService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

// 회원 전용 (SecurityConfig: /api/** 나머지는 USER·ADMIN). 내 주문만 보인다 (회원 번호는 세션에서)
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "주문", description = "주문서·결제·주문 조회·취소 API")
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "주문 내역",
            description = "내 주문을 최신순으로 페이지 조회. status = ORDERED / PREPARING / SHIPPING / DELIVERED / CANCELED (선택). "
                    + "상품명·옵션명·단가는 주문 당시 값. cancelable = 주문 완료(ORDERED)일 때만 true")
    @GetMapping
    public PageResponseDto<OrderSummaryDto> getOrders(
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @Parameter(hidden = true) @AuthenticationPrincipal CustomOAuth2User user) {
        return orderService.getOrders(user.getMemberId(), status, page, size);
    }
}
