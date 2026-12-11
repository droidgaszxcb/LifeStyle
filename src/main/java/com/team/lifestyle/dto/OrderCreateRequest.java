package com.team.lifestyle.dto;

import java.util.List;

// POST /api/orders 본문 (결제하기, F-ORD-03)
//   requestId      주문서 작성(preview)에서 받은 값 그대로. 같은 값으로 다시 오면 주문을 새로 만들지 않는다
//   path, items    주문서와 같음. 가격은 받지 않는다
//   받는 분·주소   주문에 복사해서 저장 (주소록을 나중에 고쳐도 이 주문은 그대로)
//   paymentMethod  CARD / BANK_TRANSFER / KAKAO_PAY / NAVER_PAY (모의 결제)
//   saveAddress    true면 이 주소를 내 배송지에도 저장 (addressName 없으면 "주문 배송지"), setDefault면 기본 배송지로
public record OrderCreateRequest(
        String requestId,
        String path,
        List<OrderLineRequest> items,
        String recipientName,
        String recipientPhone,
        String postalCode,
        String address,
        String detailAddress,
        String deliveryRequest,
        String paymentMethod,
        Boolean saveAddress,
        Boolean setDefault,
        String addressName) {
}
