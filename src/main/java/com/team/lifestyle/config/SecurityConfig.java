package com.team.lifestyle.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

import com.team.lifestyle.service.CustomOAuth2LoginSuccessHandler;
import com.team.lifestyle.service.CustomOAuth2UserService;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
	
	private final CustomOAuth2UserService service;
	private final CustomOAuth2LoginSuccessHandler handler;
	
	@Bean
	SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		
		// CORS 설정
        http.cors(Customizer.withDefaults());
		
        //csrf
		http.csrf(auth -> auth.spa());
		
		//폼 로그인(X)
		http.formLogin(auth -> auth.disable());
		
		//인증 헤더도 사용 안함
		http.httpBasic(auth -> auth.disable());
		
		//허가 URL
        http.authorizeHttpRequests(auth -> auth
                // 소셜 로그인
                .requestMatchers(
                    "/oauth2/**",
                    "/login/**",
                    "/error"
                ).permitAll()
                // 로그인 상태 조회
                .requestMatchers(
                    HttpMethod.GET, "/api/auth/me"
                ).permitAll()
                .requestMatchers(
                    HttpMethod.POST, "/api/auth/signup"
                ).hasRole("GUEST")
                // 관리자
                .requestMatchers(
                    "/api/admin/**"
                ).hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/test/db").permitAll()
                // Swagger
                .requestMatchers(
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/v3/api-docs",
                    "/v3/api-docs/**",
                    "/v3/api-docs.yaml"
                ).permitAll()
                // 나머지 요청
                .anyRequest().hasAnyRole("USER", "ADMIN")
            );
		
		//OAuth2 설정
        http.oauth2Login(auth -> auth
                .successHandler(handler)
                .failureUrl("/login?error")
                .userInfoEndpoint(config ->
                    config.userService(service)
                )
            );
		
		//로그아웃(우리 사이트에서 로그아웃(O), 구글 로그아웃(X))
        http.logout(auth -> auth
                .logoutUrl("/api/auth/logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .logoutSuccessHandler((request, response, authentication) -> {
                    response.setStatus(204);
                })
            );
		
		return http.build();
		
	}
}
