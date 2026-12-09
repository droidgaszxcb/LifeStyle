package com.team.lifestyle.service;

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
import com.team.lifestyle.dto.ProductListDto;
import com.team.lifestyle.entity.ProductEntity;
import com.team.lifestyle.entity.ProductImageEntity;
import com.team.lifestyle.enums.ProductImageType;
import com.team.lifestyle.enums.ProductSaleStatus;
import com.team.lifestyle.repository.ProductImageRepository;
import com.team.lifestyle.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

    // 목록에 보여 줄 판매 상태 (판매 중지·삭제 상품은 숨김)
    private static final List<ProductSaleStatus> VISIBLE_STATUSES =
            List.of(ProductSaleStatus.ON_SALE, ProductSaleStatus.SOLD_OUT);

    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;

    // 이미지 주소 앞부분 (로컬: /images/). 공통 이미지 주소 클래스가 생기면 그쪽으로 옮긴다
    @Value("${app.image.base-url}")
    private String imageBaseUrl;

    @Transactional(readOnly = true)
    public PageResponseDto<ProductListDto> getProducts(int page, int size, String sort) {
        PageRequest pageRequest = PageResponseDto.toPageRequest(page, size, toSort(sort));
        Page<ProductEntity> result = productRepository.findBySaleStatusIn(VISIBLE_STATUSES, pageRequest);

        Map<Long, String> mainImageUrls = findMainImageUrls(result.getContent());

        return PageResponseDto.from(result,
                product -> ProductListDto.from(product, mainImageUrls.get(product.getProductId())));
    }

    // 이번 페이지 상품들의 대표 이미지를 한 번에 조회해서 상품 번호 → 이미지 주소로 정리
    private Map<Long, String> findMainImageUrls(List<ProductEntity> products) {
        List<Long> productIds = products.stream()
                .map(ProductEntity::getProductId)
                .toList();

        Map<Long, String> urls = new HashMap<>();
        if (productIds.isEmpty()) {
            return urls;
        }

        List<ProductImageEntity> images = productImageRepository
                .findByProductIdInAndImageTypeOrderBySortOrderAsc(productIds, ProductImageType.MAIN);
        for (ProductImageEntity image : images) {
            // sortOrder 순으로 왔으므로 상품마다 첫 번째 이미지만 사용
            urls.putIfAbsent(image.getProductId(), imageBaseUrl + image.getImagePath());
        }
        return urls;
    }

    // 정렬 이름 → Sort. 모르는 값은 최신순
    private Sort toSort(String sort) {
        Sort order = switch (sort) {
            case "priceAsc" -> Sort.by(Sort.Direction.ASC, "basePrice");
            case "priceDesc" -> Sort.by(Sort.Direction.DESC, "basePrice");
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };
        // 값이 같을 때 순서가 바뀌지 않도록 번호로 한 번 더 정렬
        return order.and(Sort.by(Sort.Direction.DESC, "productId"));
    }
}
