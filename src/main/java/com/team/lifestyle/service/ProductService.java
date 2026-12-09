package com.team.lifestyle.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.team.lifestyle.dto.PageResponseDto;
import com.team.lifestyle.dto.ProductListDto;
import com.team.lifestyle.entity.ProductEntity;
import com.team.lifestyle.enums.ProductSaleStatus;
import com.team.lifestyle.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

    // 목록에 보여 줄 판매 상태 (판매 중지·삭제 상품은 숨김)
    private static final List<ProductSaleStatus> VISIBLE_STATUSES =
            List.of(ProductSaleStatus.ON_SALE, ProductSaleStatus.SOLD_OUT);

    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public PageResponseDto<ProductListDto> getProducts(int page, int size, String sort) {
        PageRequest pageRequest = PageResponseDto.toPageRequest(page, size, toSort(sort));
        Page<ProductEntity> result = productRepository.findBySaleStatusIn(VISIBLE_STATUSES, pageRequest);
        return PageResponseDto.from(result, ProductListDto::from);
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