package com.team.lifestyle.dto;

import com.team.lifestyle.enums.MemberRole;
import com.team.lifestyle.enums.MemberStatus;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
//소셜 로그인 인증 정보용
public class OAuth2MemberDto {
    private Long memberId;
    private String provider;
    private String providerUserId;
    private String email;
    private String name;
    private String nickname;
    private MemberRole role;
    private MemberStatus status;
}
