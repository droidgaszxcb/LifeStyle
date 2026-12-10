package com.team.lifestyle.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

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
import com.team.lifestyle.support.TestEntities;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final Long ME = 2L;
    private static final PageRequest FIRST_PAGE = PageRequest.of(0, 10);

    @Mock private OrderRepository orderRepository;
    @Mock private OrderItemRepository orderItemRepository;
    @Mock private ProductOptionRepository productOptionRepository;
    @Mock private ProductService productService;

    @InjectMocks
    private OrderService orderService;

    private OrderEntity order(Long orderId, OrderStatus status) {
        return TestEntities.create(OrderEntity.class, "orderId", orderId, "memberId", ME, "orderStatus", status,
                "totalAmount", 100000L, "createdAt", LocalDateTime.of(2026, 12, 1, 10, 0));
    }

    private OrderItemEntity item(Long orderItemId, Long orderId, Long optionId, String name) {
        return TestEntities.create(OrderItemEntity.class, "orderItemId", orderItemId, "orderId", orderId,
                "productOptionId", optionId, "productName", name, "optionName", "블랙 / M", "unitPrice", 50000L, "quantity", 1);
    }

    @Test
    @DisplayName("status가 없으면 전체, 주문마다 자기 상품만 붙고, 주문 완료만 취소 가능")
    void getOrdersGroupsItemsByOrder() {
        when(orderRepository.findByMemberIdOrderByCreatedAtDescOrderIdDesc(ME, FIRST_PAGE)).thenReturn(
                new PageImpl<>(List.of(order(14L, OrderStatus.ORDERED), order(2L, OrderStatus.DELIVERED)), FIRST_PAGE, 2));
        when(orderItemRepository.findByOrderIdInOrderByOrderItemIdAsc(List.of(14L, 2L))).thenReturn(List.of(
                item(3L, 2L, 51L, "니트"), item(20L, 14L, 51L, "니트"), item(21L, 14L, 107L, "슬랙스")));
        when(productOptionRepository.findAllById(List.of(51L, 107L))).thenReturn(List.of(
                TestEntities.create(ProductOptionEntity.class, "productOptionId", 51L, "productId", 7L),
                TestEntities.create(ProductOptionEntity.class, "productOptionId", 107L, "productId", 14L)));
        when(productService.findMainImageUrls(List.of(7L, 14L))).thenReturn(Map.of(7L, "/images/p7.jpg"));

        PageResponseDto<OrderSummaryDto> result = orderService.getOrders(ME, null, 1, 10);

        OrderSummaryDto ordered = result.getItems().get(0);
        assertEquals(14L, ordered.orderId());
        assertEquals(2, ordered.itemCount());
        assertEquals(List.of("니트", "슬랙스"), ordered.items().stream().map(i -> i.productName()).toList());
        assertEquals(7L, ordered.items().get(0).productId());
        assertEquals("/images/p7.jpg", ordered.items().get(0).imageUrl());
        assertNull(ordered.items().get(1).imageUrl());
        assertTrue(ordered.cancelable());

        OrderSummaryDto delivered = result.getItems().get(1);
        assertEquals(1, delivered.itemCount());
        assertFalse(delivered.cancelable());
    }

    @Test
    @DisplayName("status를 주면 그 상태로 거른다 (소문자·공백도 허용)")
    void getOrdersByStatus() {
        when(orderRepository.findByMemberIdAndOrderStatusOrderByCreatedAtDescOrderIdDesc(ME, OrderStatus.DELIVERED, FIRST_PAGE))
                .thenReturn(new PageImpl<>(List.of(), FIRST_PAGE, 0));

        PageResponseDto<OrderSummaryDto> result = orderService.getOrders(ME, " delivered ", 1, 10);

        assertEquals(0, result.getTotalElements());
        verify(orderRepository).findByMemberIdAndOrderStatusOrderByCreatedAtDescOrderIdDesc(ME, OrderStatus.DELIVERED, FIRST_PAGE);
        verifyNoInteractions(orderItemRepository);
    }

    @Test
    @DisplayName("없는 상태 값이면 400이고 조회하지 않는다")
    void rejectsUnknownStatus() {
        BusinessException e = assertThrows(BusinessException.class, () -> orderService.getOrders(ME, "ABC", 1, 10));

        assertEquals(ErrorCode.INVALID_INPUT, e.getErrorCode());
        assertEquals("status", e.getErrors().get(0).field());
        verifyNoInteractions(orderRepository);
    }

    @Test
    @DisplayName("옵션이 DB에서 사라진 주문 상품도 주문 당시 이름·단가로 보여 준다 (상품 링크·사진만 없음)")
    void itemWithMissingOption() {
        when(orderRepository.findByMemberIdOrderByCreatedAtDescOrderIdDesc(any(), any())).thenReturn(
                new PageImpl<>(List.of(order(1L, OrderStatus.DELIVERED)), FIRST_PAGE, 1));
        when(orderItemRepository.findByOrderIdInOrderByOrderItemIdAsc(List.of(1L)))
                .thenReturn(List.of(item(1L, 1L, 999L, "단종된 셔츠")));
        when(productOptionRepository.findAllById(List.of(999L))).thenReturn(List.of());

        OrderSummaryDto order = orderService.getOrders(ME, null, 1, 10).getItems().get(0);

        assertEquals("단종된 셔츠", order.items().get(0).productName());
        assertEquals(50000L, order.items().get(0).unitPrice());
        assertNull(order.items().get(0).productId());
    }
}
