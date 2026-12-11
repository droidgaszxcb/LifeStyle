package com.team.lifestyle.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.team.lifestyle.dto.AddressDto;
import com.team.lifestyle.dto.CartItemDto;
import com.team.lifestyle.dto.OrderLineRequest;
import com.team.lifestyle.dto.OrderPreviewDto;
import com.team.lifestyle.dto.OrderPreviewRequest;
import com.team.lifestyle.entity.CartItemEntity;
import com.team.lifestyle.enums.CartItemStatus;
import com.team.lifestyle.enums.OrderPath;
import com.team.lifestyle.enums.PaymentMethod;
import com.team.lifestyle.exception.BusinessException;
import com.team.lifestyle.exception.ErrorCode;
import com.team.lifestyle.repository.CartItemRepository;
import com.team.lifestyle.support.TestEntities;

@ExtendWith(MockitoExtension.class)
class OrderCreateServiceTest {

    private static final Long ME = 2L;

    @Mock private CartService cartService;
    @Mock private CartItemRepository cartItemRepository;
    @Mock private AddressService addressService;

    @InjectMocks
    private OrderCreateService orderCreateService;

    private CartItemDto line(Long cartItemId, Long optionId, Long unitPrice, int quantity, CartItemStatus status) {
        return new CartItemDto(cartItemId, 1L, "상품" + optionId, "브랜드", null, optionId, "블랙 / L", "블랙", "L",
                unitPrice, 0L, unitPrice, quantity, 10, status, status == CartItemStatus.AVAILABLE);
    }

    private CartItemEntity cartItem(Long cartItemId, Long optionId) {
        return TestEntities.create(CartItemEntity.class, "cartItemId", cartItemId, "memberId", ME,
                "productOptionId", optionId, "quantity", 1);
    }

    @Test
    @DisplayName("바로 구매: 서버가 계산한 합계, 배송비 0원, 배송지·결제 수단·요청 ID를 준다")
    void previewDirect() {
        when(cartService.describe(List.of(new CartService.Line(null, 51L, 2), new CartService.Line(null, 107L, 1))))
                .thenReturn(List.of(line(null, 51L, 45000L, 2, CartItemStatus.AVAILABLE),
                        line(null, 107L, 59000L, 1, CartItemStatus.AVAILABLE)));
        AddressDto home = new AddressDto(1L, "집", "김민준", "010-1000-0001", "04524", "서울", "101호", true);
        when(addressService.getAddresses(ME)).thenReturn(List.of(home));

        OrderPreviewDto preview = orderCreateService.preview(ME, new OrderPreviewRequest(" direct ",
                List.of(new OrderLineRequest(51L, 2), new OrderLineRequest(107L, 1))));

        assertEquals(OrderPath.DIRECT, preview.path());
        assertEquals(3, preview.totalQuantity());
        assertEquals(149000L, preview.productAmount()); // 45000 × 2 + 59000
        assertEquals(0L, preview.shippingFee());
        assertEquals(149000L, preview.totalAmount());
        assertTrue(preview.orderable());
        assertEquals(List.of(home), preview.addresses());
        assertEquals(Arrays.asList(PaymentMethod.values()), preview.paymentMethods());
        UUID.fromString(preview.requestId()); // UUID 형식이 아니면 예외
        verifyNoInteractions(cartItemRepository); // 바로 구매는 장바구니를 보지 않는다
    }

    @Test
    @DisplayName("요청 ID는 주문서를 열 때마다 새로 발급된다")
    void previewIssuesNewRequestId() {
        when(cartService.describe(any())).thenReturn(List.of(line(null, 51L, 45000L, 1, CartItemStatus.AVAILABLE)));
        OrderPreviewRequest request = new OrderPreviewRequest("DIRECT", List.of(new OrderLineRequest(51L, 1)));

        assertNotEquals(orderCreateService.preview(ME, request).requestId(),
                orderCreateService.preview(ME, request).requestId());
    }

    @Test
    @DisplayName("장바구니 주문: 옵션마다 내 장바구니 번호를 붙여서 계산한다")
    void previewCart() {
        when(cartItemRepository.findByMemberIdOrderByCreatedAtDescCartItemIdDesc(ME))
                .thenReturn(List.of(cartItem(31L, 107L), cartItem(30L, 51L)));
        when(cartService.describe(List.of(new CartService.Line(30L, 51L, 1))))
                .thenReturn(List.of(line(30L, 51L, 45000L, 1, CartItemStatus.AVAILABLE)));

        OrderPreviewDto preview = orderCreateService.preview(ME,
                new OrderPreviewRequest("CART", List.of(new OrderLineRequest(51L, 1))));

        assertEquals(30L, preview.items().get(0).cartItemId());
    }

    @Test
    @DisplayName("장바구니 주문인데 장바구니에 없는 옵션이면 404 (몇 번째 줄인지 알려 준다)")
    void previewCartMissingItem() {
        when(cartItemRepository.findByMemberIdOrderByCreatedAtDescCartItemIdDesc(ME)).thenReturn(List.of(cartItem(30L, 51L)));

        BusinessException e = assertThrows(BusinessException.class, () -> orderCreateService.preview(ME,
                new OrderPreviewRequest("CART", List.of(new OrderLineRequest(51L, 1), new OrderLineRequest(999L, 1)))));

        assertEquals(ErrorCode.CART_ITEM_NOT_FOUND, e.getErrorCode());
        assertEquals("items[1].optionId", e.getErrors().get(0).field());
        verifyNoInteractions(cartService);
    }

    @Test
    @DisplayName("살 수 없는 상품이 하나라도 있으면 orderable = false, 합계·수량은 살 수 있는 상품만")
    void previewNotOrderable() {
        when(cartService.describe(any())).thenReturn(List.of(
                line(null, 51L, 45000L, 1, CartItemStatus.AVAILABLE),
                line(null, 60L, 30000L, 1, CartItemStatus.SOLD_OUT),
                line(null, 70L, null, 1, CartItemStatus.DELETED)));

        OrderPreviewDto preview = orderCreateService.preview(ME, new OrderPreviewRequest("DIRECT", List.of(
                new OrderLineRequest(51L, 1), new OrderLineRequest(60L, 1), new OrderLineRequest(70L, 1))));

        assertFalse(preview.orderable());
        assertEquals(45000L, preview.productAmount());
        assertEquals(1, preview.totalQuantity());
    }

    @Test
    @DisplayName("입력 검사: 경로·상품 없음, 모르는 경로 → 400")
    void previewValidatesPathAndItems() {
        assertEquals("path", assertThrows(BusinessException.class,
                () -> orderCreateService.preview(ME, null)).getErrors().get(0).field());
        assertEquals("path", assertThrows(BusinessException.class, () -> orderCreateService.preview(ME,
                new OrderPreviewRequest("SHOP", List.of(new OrderLineRequest(1L, 1))))).getErrors().get(0).field());
        assertEquals("items", assertThrows(BusinessException.class, () -> orderCreateService.preview(ME,
                new OrderPreviewRequest("DIRECT", List.of()))).getErrors().get(0).field());

        verifyNoInteractions(cartService, cartItemRepository, addressService);
    }

    @Test
    @DisplayName("입력 검사: 옵션 없음·같은 옵션 두 번·수량 0과 100 → 문제 칸을 모두 모아서 400")
    void previewValidatesLines() {
        BusinessException e = assertThrows(BusinessException.class, () -> orderCreateService.preview(ME,
                new OrderPreviewRequest("DIRECT", List.of(
                        new OrderLineRequest(null, 1),
                        new OrderLineRequest(51L, 0),
                        new OrderLineRequest(51L, 100)))));

        assertEquals(ErrorCode.INVALID_INPUT, e.getErrorCode());
        assertEquals(List.of("items[0].optionId", "items[1].quantity", "items[2].optionId", "items[2].quantity"),
                e.getErrors().stream().map(error -> error.field()).toList());
        verifyNoInteractions(cartService);
    }

    @Test
    @DisplayName("배송지 목록은 배송지 API와 같은 것을 쓴다")
    void previewUsesAddressService() {
        when(cartService.describe(any())).thenReturn(List.of(line(null, 51L, 45000L, 1, CartItemStatus.AVAILABLE)));

        orderCreateService.preview(ME, new OrderPreviewRequest("DIRECT", List.of(new OrderLineRequest(51L, 1))));

        verify(addressService).getAddresses(ME);
    }
}
