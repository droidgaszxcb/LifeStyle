package com.team.lifestyle.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.team.lifestyle.dto.OrderItemDto;
import com.team.lifestyle.dto.OrderSummaryDto;
import com.team.lifestyle.dto.PageResponseDto;
import com.team.lifestyle.entity.OrderEntity;
import com.team.lifestyle.entity.OrderItemEntity;
import com.team.lifestyle.entity.ProductOptionEntity;
import com.team.lifestyle.enums.OrderStatus;
import com.team.lifestyle.exception.BusinessException;
import com.team.lifestyle.exception.ErrorCode;
import com.team.lifestyle.repository.OrderItemRepository;
import com.team.lifestyle.repository.OrderRepository;
import com.team.lifestyle.repository.ProductOptionRepository;

import lombok.RequiredArgsConstructor;

// 주문 조회 (주문 내역 F-MYP-03). memberId는 항상 로그인 세션에서 받는다 (URL에 회원 번호를 넣지 않음)
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductOptionRepository productOptionRepository;
    private final ProductService productService;

    // 내 주문 내역 (최신순, 페이지). status를 주면 그 상태만
    public PageResponseDto<OrderSummaryDto> getOrders(Long memberId, String status, int page, int size) {
        OrderStatus orderStatus = parseStatus(status);
        PageRequest pageRequest = PageResponseDto.toPageRequest(page, size, Sort.unsorted());

        // 1) 이번 페이지의 주문들 (정렬은 메서드 이름에 들어 있다)
        Page<OrderEntity> orders = orderStatus == null
                ? orderRepository.findByMemberIdOrderByCreatedAtDescOrderIdDesc(memberId, pageRequest)
                : orderRepository.findByMemberIdAndOrderStatusOrderByCreatedAtDescOrderIdDesc(
                        memberId, orderStatus, pageRequest);

        // 2) 그 주문들의 상품을 한 번에 조회해서 주문 번호별로 묶는다
        List<Long> orderIds = orders.getContent().stream().map(OrderEntity::getOrderId).toList();
        Map<Long, List<OrderItemDto>> itemsByOrder = toItemDtosByOrder(
                orderIds.isEmpty() ? List.of() : orderItemRepository.findByOrderIdInOrderByOrderItemIdAsc(orderIds));

        // 3) 주문마다 상품 목록을 붙여서 응답 모양으로
        return PageResponseDto.from(orders,
                order -> OrderSummaryDto.from(order, itemsByOrder.getOrDefault(order.getOrderId(), List.of())));
    }

    // "DELIVERED" 같은 문자열 → OrderStatus. 비었으면 전체(null), 없는 값이면 400
    private OrderStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return OrderStatus.valueOf(status.strip().toUpperCase());
        } catch (IllegalArgumentException e) {
            // valueOf가 던지는 예외(남의 예외)를 우리 오류(400)로 바꿔서 다시 던진다
            throw new BusinessException(ErrorCode.INVALID_INPUT, "status",
                    "ORDERED, PREPARING, SHIPPING, DELIVERED, CANCELED 중 하나여야 합니다.");
        }
    }

    // 주문 상품들 → 주문 번호별 화면용 목록
    // 사진과 상품 링크를 위해 옵션 → 상품 번호 → 대표 이미지를 종류별로 한 번씩만 조회한다
    private Map<Long, List<OrderItemDto>> toItemDtosByOrder(List<OrderItemEntity> items) {
        if (items.isEmpty()) {
            return Map.of();
        }
        List<Long> optionIds = items.stream().map(OrderItemEntity::getProductOptionId).distinct().toList();
        Map<Long, Long> productIdByOption = productOptionRepository.findAllById(optionIds).stream()
                .collect(Collectors.toMap(ProductOptionEntity::getProductOptionId, ProductOptionEntity::getProductId));
        Map<Long, String> imageUrls = productService.findMainImageUrls(
                productIdByOption.values().stream().distinct().toList());

        // groupingBy: 주문 번호가 같은 상품끼리 모은다. LinkedHashMap + toList로 조회 순서(orderItemId 순)를 유지
        return items.stream().collect(Collectors.groupingBy(
                OrderItemEntity::getOrderId,
                LinkedHashMap::new,
                Collectors.mapping(item -> {
                    Long productId = productIdByOption.get(item.getProductOptionId());
                    return OrderItemDto.from(item, productId, productId == null ? null : imageUrls.get(productId));
                }, Collectors.toList())));
    }
}
