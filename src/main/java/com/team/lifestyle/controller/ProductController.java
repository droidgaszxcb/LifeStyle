package com.team.lifestyle.controller;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.team.lifestyle.dto.PageResponseDto;
import com.team.lifestyle.dto.ProductListDto;
import com.team.lifestyle.dto.ProductSearchCondition;
import com.team.lifestyle.service.ProductService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "상품", description = "카테고리·상품 조회 API")
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "상품 목록·검색·필터",
            description = "판매 중·품절 상품을 페이지로 조회. 모든 조건은 선택. "
                    + "categoryId(하위 카테고리 포함), keyword(상품명·브랜드·태그·카테고리), brandId, color, sizeId, materialId, "
                    + "minPrice·maxPrice, 가구 치수 mm(minWidth~maxHeight). sort = latest(기본) / priceAsc / priceDesc / rating")
    @GetMapping
    public PageResponseDto<ProductListDto> getProducts(@ParameterObject @ModelAttribute ProductSearchCondition condition) {
        return productService.getProducts(condition);
    }
}