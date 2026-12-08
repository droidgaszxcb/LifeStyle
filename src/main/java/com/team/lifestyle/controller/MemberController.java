package com.team.lifestyle.controller;

import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.team.lifestyle.dto.CustomOAuth2User;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "회원 및 인증", description = "회원가입 및 로그인 관련 API")
public class MemberController {

	@Operation(
		    summary = "로그인 상태 조회",
		    description = "비로그인 상태 loggedIn false 반환"
		)
    @GetMapping("/me")
    public Map<String, Object> getLoginMember(
            @AuthenticationPrincipal CustomOAuth2User user) {

        if (user == null || user.getMemberId() == null) {
            return Map.of("loggedIn", false);
        }

        return Map.of(
            "loggedIn", true,
            "memberId", user.getMemberId(),
            "nickname", user.getDto().getNickname(),
            "role", user.getDto().getRole()
        );
    }
}
