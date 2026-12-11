package com.team.lifestyle.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.team.lifestyle.dto.AdminProductOptionDto;
import com.team.lifestyle.dto.AdminProductSummaryDto;
import com.team.lifestyle.dto.AdminStockDto;
import com.team.lifestyle.dto.AdminStockRequest;
import com.team.lifestyle.dto.PageResponseDto;
import com.team.lifestyle.service.AdminProductService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

// 관리자 상품 관리. /api/admin/** 는 SecurityConfig에서 ADMIN만 (아니면 403, 비로그인 401)
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "관리자 - 상품", description = "상품 목록, 옵션별 재고 조회·수정 (ADMIN만)")
public class AdminProductController {

    private final AdminProductService adminProductService;

    @Operation(summary = "상품 목록",
            description = "saleStatus = ON_SALE / SOLD_OUT / STOPPED / DELETED (없으면 전부, 판매 중지·삭제 상품도 보임), "
                    + "categoryId = 카테고리(상위면 하위까지), keyword = 상품명·브랜드·태그·카테고리. 최근 등록순. "
                    + "totalStock = 옵션 재고 합계(삭제된 옵션 제외)")
    @GetMapping("/products")
    public PageResponseDto<AdminProductSummaryDto> getProducts(
            @RequestParam(name = "saleStatus", required = false) String saleStatus,
            @RequestParam(name = "categoryId", required = false) Long categoryId,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {
        return adminProductService.getProducts(saleStatus, categoryId, keyword, page, size);
    }

    @Operation(summary = "옵션별 재고 조회",
            description = "삭제된 옵션만 빼고 판매중지·품절 옵션까지 모두. 없는 상품 404")
    @GetMapping("/products/{productId}/options")
    public List<AdminProductOptionDto> getOptions(@PathVariable("productId") Long productId) {
        return adminProductService.getOptions(productId);
    }

    @Operation(summary = "재고 수정",
            description = "{ stock, expectedStock(선택) }. stock = 0 이상 정수(최대 1,000,000). 0이면 옵션 품절, "
                    + "품절에서 채우면 판매중(판매중지는 그대로). 살 수 있는 옵션이 다 떨어지면 상품도 품절, 재입고하면 판매중 "
                    + "(판매중지·삭제 상품은 그대로). expectedStock = 화면에서 보던 재고, 그사이 주문으로 바뀌었으면 409. "
                    + "없거나 삭제된 옵션 404")
    @PatchMapping("/options/{optionId}/stock")
    public AdminStockDto changeStock(@PathVariable("optionId") Long optionId,
            @RequestBody(required = false) AdminStockRequest request) {
        return adminProductService.changeStock(optionId, request);
    }
}
