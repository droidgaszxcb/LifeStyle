package com.team.lifestyle.enums;

import java.util.Arrays;
import java.util.List;

// 정해진 색상 목록 (서버 상수). DB에는 한글 이름(displayName)으로 저장한다
// 팀에서 색상 목록이 정해지면 여기만 고치면 된다
public enum ProductColor {
    BLACK("블랙"),
    WHITE("화이트"),
    GRAY("그레이"),
    CHARCOAL("차콜"),
    NAVY("네이비"),
    BLUE("블루"),
    BEIGE("베이지"),
    IVORY("아이보리"),
    KHAKI("카키"),
    BROWN("브라운"),
    OAK("오크"),
    WALNUT("월넛");

    private final String displayName;

    ProductColor(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    // 화면에 보여 줄 색상 이름 목록 (정의한 순서대로)
    public static List<String> displayNames() {
        return Arrays.stream(values()).map(ProductColor::getDisplayName).toList();
    }

    // 정해진 색상인지 (관리자 상품 등록에서 입력값 확인용)
    public static boolean isValid(String displayName) {
        return Arrays.stream(values()).anyMatch(color -> color.displayName.equals(displayName));
    }
}
