package com.team.lifestyle.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.team.lifestyle.dto.CartItemDto;
import com.team.lifestyle.dto.ErrorResponseDto.FieldErrorDto;
import com.team.lifestyle.dto.OrderLineRequest;
import com.team.lifestyle.dto.OrderPreviewDto;
import com.team.lifestyle.dto.OrderPreviewRequest;
import com.team.lifestyle.entity.CartItemEntity;
import com.team.lifestyle.enums.OrderPath;
import com.team.lifestyle.enums.PaymentMethod;
import com.team.lifestyle.exception.BusinessException;
import com.team.lifestyle.exception.ErrorCode;
import com.team.lifestyle.repository.CartItemRepository;

import lombok.RequiredArgsConstructor;

// 주문 만들기: 주문서 작성(F-ORD-01), 결제하기(F-ORD-03)
// 화면이 보낸 가격은 믿지 않는다. 옵션 번호와 수량만 받아서 서버가 지금 가격·판매 상태로 다시 계산한다
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderCreateService {

    // 한 주문에 담을 수 있는 옵션 수 (장바구니 한 번에 지우기와 같은 기준)
    private static final int MAX_LINES = 100;
    // 배송비 (명세: 0원)
    private static final long SHIPPING_FEE = 0L;

    private final CartService cartService;
    private final CartItemRepository cartItemRepository;
    private final AddressService addressService;

    // 주문서 작성. 저장하지 않고 계산 결과 + 저장된 배송지 + 요청 ID만 돌려준다
    public OrderPreviewDto preview(Long memberId, OrderPreviewRequest request) {
        // 1) 입력 검사: 경로, 옵션 번호, 수량, 중복
        OrderPath path = parsePath(request == null ? null : request.path());
        List<OrderLineRequest> lines = validateLines(request == null ? null : request.items());

        // 2) 장바구니에서 왔으면 정말 내 장바구니에 있는 옵션인지 (장바구니 번호도 같이 찾아 둔다)
        Map<Long, Long> cartItemIdByOption = path == OrderPath.CART ? findInCart(memberId, lines) : Map.of();

        // 3) 지금 가격·판매 상태 계산 (장바구니 화면과 같은 코드)
        List<CartItemDto> items = cartService.describe(lines.stream()
                .map(line -> new CartService.Line(cartItemIdByOption.get(line.optionId()), line.optionId(), line.quantity()))
                .toList());

        // 4) 합계는 지금 살 수 있는(AVAILABLE) 상품만 더한다
        //    품절·삭제 상품까지 더하면 낼 수 없는 금액이 보이므로. 그런 상품이 하나라도 있으면 orderable = false
        List<CartItemDto> purchasable = items.stream().filter(CartItemDto::purchasable).toList();
        long productAmount = purchasable.stream().mapToLong(item -> item.unitPrice() * item.quantity()).sum();
        int totalQuantity = purchasable.stream().mapToInt(CartItemDto::quantity).sum();
        boolean orderable = purchasable.size() == items.size();

        return new OrderPreviewDto(
                UUID.randomUUID().toString(),
                path,
                items,
                totalQuantity,
                productAmount,
                SHIPPING_FEE,
                productAmount + SHIPPING_FEE,
                orderable,
                addressService.getAddresses(memberId),
                List.of(PaymentMethod.values()));
    }

    // "CART" / "DIRECT" → OrderPath. 없거나 다른 값이면 400
    private OrderPath parsePath(String path) {
        if (path == null || path.isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "path", "주문 경로(CART 또는 DIRECT)가 필요합니다.");
        }
        try {
            return OrderPath.valueOf(path.strip().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "path", "CART 또는 DIRECT여야 합니다.");
        }
    }

    // 주문할 줄들 검사. 문제가 있는 칸을 모두 모아서 한 번에 400으로 알려 준다
    private List<OrderLineRequest> validateLines(List<OrderLineRequest> items) {
        if (items == null || items.isEmpty()) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "items", "주문할 상품을 선택해 주세요.");
        }
        if (items.size() > MAX_LINES) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "items", "한 번에 " + MAX_LINES + "개까지 주문할 수 있습니다.");
        }
        List<FieldErrorDto> errors = new ArrayList<>();
        Set<Long> seen = new HashSet<>();
        for (int i = 0; i < items.size(); i++) {
            OrderLineRequest line = items.get(i);
            String field = "items[" + i + "]";
            if (line == null || line.optionId() == null) {
                errors.add(new FieldErrorDto(field + ".optionId", "옵션을 선택해 주세요."));
            } else if (!seen.add(line.optionId())) {
                // 같은 옵션을 두 줄로 보내면 수량이 헷갈리므로 거부 (화면에서 한 줄로 합쳐서 보낸다)
                errors.add(new FieldErrorDto(field + ".optionId", "같은 옵션이 두 번 들어 있습니다."));
            }
            Integer quantity = line == null ? null : line.quantity();
            if (quantity == null || quantity < 1 || quantity > CartService.MAX_QUANTITY) {
                errors.add(new FieldErrorDto(field + ".quantity", "수량은 1~" + CartService.MAX_QUANTITY + "개여야 합니다."));
            }
        }
        if (!errors.isEmpty()) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, errors);
        }
        return items;
    }

    // 장바구니 주문: 옵션마다 내 장바구니 번호를 찾는다. 없는 옵션이 있으면 404 (다른 창에서 지웠을 수 있음)
    private Map<Long, Long> findInCart(Long memberId, List<OrderLineRequest> lines) {
        Map<Long, Long> cartItemIdByOption = cartItemRepository.findByMemberIdOrderByCreatedAtDescCartItemIdDesc(memberId)
                .stream()
                .collect(Collectors.toMap(CartItemEntity::getProductOptionId, CartItemEntity::getCartItemId));
        List<FieldErrorDto> missing = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            if (!cartItemIdByOption.containsKey(lines.get(i).optionId())) {
                missing.add(new FieldErrorDto("items[" + i + "].optionId",
                        "장바구니에 없는 상품입니다. 장바구니를 새로고침해 주세요."));
            }
        }
        if (!missing.isEmpty()) {
            throw new BusinessException(ErrorCode.CART_ITEM_NOT_FOUND, missing);
        }
        return cartItemIdByOption;
    }
}
