package com.team.lifestyle.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.team.lifestyle.dto.OrderDetailDto;
import com.team.lifestyle.dto.OrderItemDto;
import com.team.lifestyle.dto.OrderSummaryDto;
import com.team.lifestyle.dto.PageResponseDto;
import com.team.lifestyle.entity.OrderEntity;
import com.team.lifestyle.entity.OrderItemEntity;
import com.team.lifestyle.entity.OrderStatusHistoryEntity;
import com.team.lifestyle.entity.ProductEntity;
import com.team.lifestyle.entity.ProductOptionEntity;
import com.team.lifestyle.entity.ReviewEntity;
import com.team.lifestyle.enums.OrderStatus;
import com.team.lifestyle.enums.ProductSaleStatus;
import com.team.lifestyle.exception.BusinessException;
import com.team.lifestyle.exception.ErrorCode;
import com.team.lifestyle.repository.OrderItemRepository;
import com.team.lifestyle.repository.OrderRepository;
import com.team.lifestyle.repository.OrderStatusHistoryRepository;
import com.team.lifestyle.repository.PaymentRepository;
import com.team.lifestyle.repository.ProductOptionRepository;
import com.team.lifestyle.repository.ProductRepository;
import com.team.lifestyle.repository.ReviewRepository;

import lombok.RequiredArgsConstructor;

// 주문 조회: 주문 내역(F-MYP-03), 주문 상세(F-ORD-04, F-MYP-04)
// memberId는 항상 로그인 세션에서 받는다 (URL에 회원 번호를 넣지 않음)
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductOptionRepository productOptionRepository;
    private final ProductRepository productRepository;
    private final PaymentRepository paymentRepository;
    private final OrderStatusHistoryRepository orderStatusHistoryRepository;
    private final ReviewRepository reviewRepository;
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
        List<OrderItemEntity> items = orderIds.isEmpty() ? List.of()
                : orderItemRepository.findByOrderIdInOrderByOrderItemIdAsc(orderIds);
        ItemLookup lookup = lookUp(items);
        // groupingBy: 주문 번호가 같은 상품끼리 모은다. LinkedHashMap + toList로 조회 순서(orderItemId 순)를 유지
        Map<Long, List<OrderItemDto>> itemsByOrder = items.stream().collect(Collectors.groupingBy(
                OrderItemEntity::getOrderId, LinkedHashMap::new,
                Collectors.mapping(lookup::toDto, Collectors.toList())));

        // 3) 주문마다 상품 목록을 붙여서 응답 모양으로
        return PageResponseDto.from(orders,
                order -> OrderSummaryDto.from(order, itemsByOrder.getOrDefault(order.getOrderId(), List.of())));
    }

    // 주문 상세. 없으면 404, 남의 주문이면 403
    public OrderDetailDto getOrder(Long memberId, Long orderId) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));
        if (!order.getMemberId().equals(memberId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        // 1) 주문 상품 + 사진·상품 링크 (주문 내역과 같은 코드)
        List<OrderItemEntity> items = orderItemRepository.findByOrderIdInOrderByOrderItemIdAsc(List.of(orderId));
        ItemLookup lookup = lookUp(items);

        // 2) 리뷰 버튼: 이미 쓴 리뷰 + 상품 삭제 여부
        Map<Long, ReviewEntity> reviews = items.isEmpty() ? Map.of()
                : reviewRepository.findByOrderItemIdIn(items.stream().map(OrderItemEntity::getOrderItemId).toList())
                        .stream().collect(Collectors.toMap(ReviewEntity::getOrderItemId, Function.identity()));
        Map<Long, ProductSaleStatus> productStatuses = productRepository
                .findAllById(lookup.productIds()).stream()
                .collect(Collectors.toMap(ProductEntity::getProductId, ProductEntity::getSaleStatus));
        boolean delivered = order.getOrderStatus() == OrderStatus.DELIVERED;

        List<OrderDetailDto.Item> itemDtos = items.stream().map(item -> {
            OrderItemDto base = lookup.toDto(item);
            ReviewEntity review = reviews.get(item.getOrderItemId());
            // 리뷰 작성 API(ReviewWriteService)와 같은 조건: 배송 완료 + 리뷰 없음 + 삭제되지 않은 상품
            boolean productAlive = base.productId() != null
                    && productStatuses.get(base.productId()) != ProductSaleStatus.DELETED;
            boolean reviewable = delivered && review == null && productAlive;
            return OrderDetailDto.Item.of(base, reviewable,
                    review == null ? null : review.getReviewId(),
                    review == null ? null : review.getRating());
        }).toList();

        // 3) 결제·상태 기록·취소 정보
        OrderDetailDto.Payment payment = paymentRepository.findByOrderId(orderId)
                .map(p -> new OrderDetailDto.Payment(p.getPaymentMethod(), p.getPaymentStatus(),
                        p.getPaymentAmount(), p.getPaidAt(), p.getCancelledAt()))
                .orElse(null);
        List<OrderStatusHistoryEntity> histories =
                orderStatusHistoryRepository.findByOrderIdOrderByChangedAtAscOrderStatusHistoryIdAsc(orderId);

        return new OrderDetailDto(
                order.getOrderId(),
                order.getCreatedAt(),
                order.getOrderStatus(),
                order.getTotalAmount(),
                order.getOrderStatus() == OrderStatus.ORDERED,
                itemDtos,
                new OrderDetailDto.Shipping(order.getRecipientName(), order.getRecipientPhone(),
                        order.getPostalCode(), order.getAddress(), order.getDetailAddress(), order.getDeliveryRequest()),
                payment,
                toCancel(order, histories),
                histories.stream().map(h -> new OrderDetailDto.History(
                        h.getBeforeStatus(), h.getAfterStatus(), h.getActorRole(), h.getChangedAt())).toList());
    }

    // 취소된 주문이면 마지막 "→ CANCELED" 기록에서 누가·왜 취소했는지 꺼낸다
    private OrderDetailDto.Cancel toCancel(OrderEntity order, List<OrderStatusHistoryEntity> histories) {
        if (order.getOrderStatus() != OrderStatus.CANCELED) {
            return null;
        }
        OrderStatusHistoryEntity canceled = histories.stream()
                .filter(h -> h.getAfterStatus() == OrderStatus.CANCELED)
                .reduce((first, second) -> second)
                .orElse(null);
        return new OrderDetailDto.Cancel(
                canceled == null ? null : canceled.getActorRole(),
                canceled == null ? null : canceled.getCancelReason(),
                canceled == null ? null : canceled.getReasonDetail(),
                order.getCancelledAt());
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

    // 주문 상품 → 화면용으로 바꿀 때 필요한 것: 옵션 → 상품 번호, 상품 → 대표 이미지
    // 종류별로 한 번씩만 조회해 둔다 (상품마다 조회하면 N+1)
    private ItemLookup lookUp(List<OrderItemEntity> items) {
        if (items.isEmpty()) {
            return new ItemLookup(List.of(), Map.of(), Map.of());
        }
        List<Long> optionIds = items.stream().map(OrderItemEntity::getProductOptionId).distinct().toList();
        Map<Long, Long> productIdByOption = productOptionRepository.findAllById(optionIds).stream()
                .collect(Collectors.toMap(ProductOptionEntity::getProductOptionId, ProductOptionEntity::getProductId));
        // 상품 번호는 주문 상품 순서대로 (HashMap 순서는 매번 달라질 수 있어서 옵션 목록 기준으로 꺼낸다)
        List<Long> productIds = optionIds.stream().map(productIdByOption::get)
                .filter(Objects::nonNull).distinct().toList();
        Map<Long, String> imageUrls = productService.findMainImageUrls(productIds);
        return new ItemLookup(productIds, productIdByOption, imageUrls);
    }

    // 조회해 둔 결과를 담아 두는 작은 묶음 (이 클래스 안에서만 사용)
    private record ItemLookup(List<Long> productIds, Map<Long, Long> productIdByOption, Map<Long, String> imageUrls) {

        OrderItemDto toDto(OrderItemEntity item) {
            Long productId = productIdByOption.get(item.getProductOptionId());
            return OrderItemDto.from(item, productId, productId == null ? null : imageUrls.get(productId));
        }
    }
}
