package com.team.lifestyle.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.team.lifestyle.dto.PageResponseDto;
import com.team.lifestyle.dto.ReviewDto;
import com.team.lifestyle.entity.ReviewImageEntity;
import com.team.lifestyle.enums.ProductSaleStatus;
import com.team.lifestyle.exception.BusinessException;
import com.team.lifestyle.exception.ErrorCode;
import com.team.lifestyle.repository.ProductRepository;
import com.team.lifestyle.repository.ReviewImageRepository;
import com.team.lifestyle.repository.ReviewQueryRepository;
import com.team.lifestyle.repository.ReviewQueryRepository.ReviewRow;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ProductRepository productRepository;
    private final ReviewQueryRepository reviewQueryRepository;
    private final ReviewImageRepository reviewImageRepository;

    // 이미지 주소 앞부분 (로컬: /images/). 공통 이미지 주소 클래스가 생기면 그쪽으로 옮긴다
    @Value("${app.image.base-url}")
    private String imageBaseUrl;

    @Transactional(readOnly = true)
    public PageResponseDto<ReviewDto> getReviews(Long productId, int page, int size, String sort) {
        // 상품 상세와 같이: 없거나 삭제된 상품이면 404
        boolean productExists = productRepository.findById(productId)
                .filter(product -> product.getSaleStatus() != ProductSaleStatus.DELETED)
                .isPresent();
        if (!productExists) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }

        // 정렬은 ReviewQueryRepository가 sort로 처리하므로 여기서는 페이지만
        PageRequest pageRequest = PageResponseDto.toPageRequest(page, size, Sort.unsorted());
        Page<ReviewRow> result = reviewQueryRepository.findByProduct(productId, sort, pageRequest);

        Map<Long, List<String>> imageUrls = findImageUrls(result.getContent());

        return PageResponseDto.from(result,
                row -> ReviewDto.from(row, imageUrls.getOrDefault(row.review().getReviewId(), List.of())));
    }

    // 이번 페이지 리뷰들의 사진을 한 번에 조회해서 리뷰 번호 → 사진 주소 목록으로 정리
    private Map<Long, List<String>> findImageUrls(List<ReviewRow> rows) {
        List<Long> reviewIds = rows.stream()
                .map(row -> row.review().getReviewId())
                .toList();

        Map<Long, List<String>> urls = new HashMap<>();
        if (reviewIds.isEmpty()) {
            return urls;
        }

        for (ReviewImageEntity image : reviewImageRepository.findByReviewIdInOrderBySortOrderAsc(reviewIds)) {
            urls.computeIfAbsent(image.getReviewId(), reviewId -> new ArrayList<>())
                    .add(imageBaseUrl + image.getImagePath());
        }
        return urls;
    }
}
