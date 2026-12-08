package com.team.lifestyle.dto;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;

import lombok.Getter;

//구글용 + 네이버 + 카카오
//- 인증 객체
@Getter
public class CustomOAuth2User implements OAuth2User{

	private final OAuth2MemberDto dto;
	
    public CustomOAuth2User(OAuth2MemberDto dto) {
        this.dto = dto;
    }

	@Override
	public Map<String, Object> getAttributes() {
		//사용안함 > dto 사용
		return Map.of();
	}

	@Override
    public Collection<? extends GrantedAuthority> getAuthorities() {

        if (dto.getMemberId() == null) {
            return List.of(
                new SimpleGrantedAuthority("ROLE_GUEST")
            );
        }

        return List.of(
            new SimpleGrantedAuthority(
                "ROLE_" + dto.getRole().name()
            )
        );
    }

    @Override
    public String getName() {
        return dto.getProvider() + ":" + dto.getProviderUserId();
    }

    public Long getMemberId() {
        return dto.getMemberId();
    }
	
	
	public String getEmail() {
		
		return this.dto.getEmail();
	}
	
}
