package com.team.lifestyle.enums;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ProductColorTest {

    @Test
    @DisplayName("색상 목록은 정의한 순서대로 한글 이름을 준다")
    void displayNamesInOrder() {
        assertEquals(12, ProductColor.displayNames().size());
        assertEquals("블랙", ProductColor.displayNames().get(0));
        assertEquals("월넛", ProductColor.displayNames().get(11));
    }

    @Test
    @DisplayName("정해진 색상만 올바른 값이다")
    void isValid() {
        assertTrue(ProductColor.isValid("네이비"));
        assertFalse(ProductColor.isValid("보라"));
        assertFalse(ProductColor.isValid("BLACK"));
        assertFalse(ProductColor.isValid(null));
    }
}
