package com.team.lifestyle.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.team.lifestyle.dto.PageResponseDto;
import com.team.lifestyle.dto.ReviewDto;
import com.team.lifestyle.service.ReviewService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "리뷰", description = "상품 리뷰 API")
public class ReviewController {

    private final ReviewService reviewService;

    @Operation(summary = "리뷰 목록",
            description = "상품의 리뷰를 페이지로 조회. sort = latest(기본) / rating(평점 높은 순). "
                    + "취소된 주문의 리뷰는 제외, 탈퇴 회원은 작성자를 '탈퇴한 회원'으로 표시. 없거나 삭제된 상품은 404")
    @GetMapping("/products/{productId}/reviews")
    public PageResponseDto<ReviewDto> getReviews(
            @PathVariable("productId") Long productId,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sort", defaultValue = "latest") String sort) {
        return reviewService.getReviews(productId, page, size, sort);
    }
}
