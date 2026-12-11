package com.team.lifestyle.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

import com.team.lifestyle.config.SecurityConfig;
import com.team.lifestyle.dto.AdminStockDto;
import com.team.lifestyle.dto.AdminStockRequest;
import com.team.lifestyle.dto.CustomOAuth2User;
import com.team.lifestyle.dto.OAuth2MemberDto;
import com.team.lifestyle.enums.MemberRole;
import com.team.lifestyle.enums.MemberStatus;
import com.team.lifestyle.enums.ProductOptionStatus;
import com.team.lifestyle.enums.ProductSaleStatus;
import com.team.lifestyle.service.AdminProductService;
import com.team.lifestyle.service.CustomOAuth2LoginSuccessHandler;
import com.team.lifestyle.service.CustomOAuth2UserService;

@WebMvcTest(AdminProductController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = { "GOOGLE_CLIENT_ID=test", "GOOGLE_PASSWORD=test" })
class AdminProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean private AdminProductService adminProductService;
    @MockitoBean private CustomOAuth2UserService customOAuth2UserService;
    @MockitoBean private CustomOAuth2LoginSuccessHandler customOAuth2LoginSuccessHandler;

    private CustomOAuth2User user(MemberRole role) {
        return new CustomOAuth2User(OAuth2MemberDto.builder().memberId(role == MemberRole.ADMIN ? 1L : 2L)
                .provider("KAKAO").providerUserId("k").nickname("n").role(role).status(MemberStatus.ACTIVE).build());
    }

    @Test
    @DisplayName("비로그인 401, 일반 회원 403")
    void adminOnly() throws Exception {
        mockMvc.perform(get("/api/admin/products")).andExpect(status().isUnauthorized());
        mockMvc.perform(patch("/api/admin/options/1/stock").with(oauth2Login().oauth2User(user(MemberRole.USER))).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"stock\":1}"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(adminProductService);
    }

    @Test
    @DisplayName("재고 수정: 1.5를 1로 자르지 않고 그대로 서비스에 넘긴다 (서비스가 400 처리)")
    void stockKeepsDecimal() throws Exception {
        when(adminProductService.changeStock(eq(100L), any()))
                .thenReturn(new AdminStockDto(100L, 7L, 1, ProductOptionStatus.ON_SALE, ProductSaleStatus.ON_SALE));

        mockMvc.perform(patch("/api/admin/options/100/stock").with(oauth2Login().oauth2User(user(MemberRole.ADMIN))).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"stock\":1.5,\"expectedStock\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productSaleStatus").value("ON_SALE"));

        ArgumentCaptor<AdminStockRequest> sent = ArgumentCaptor.forClass(AdminStockRequest.class);
        verify(adminProductService).changeStock(eq(100L), sent.capture());
        assertEquals(0, new BigDecimal("1.5").compareTo(sent.getValue().stock()));
        assertEquals(3, sent.getValue().expectedStock());
    }
}
