package com.team.lifestyle.controller;

import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.team.lifestyle.repository.MemberRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/test")
@Profile("local")
@RequiredArgsConstructor
@Tag(name = "Test", description = "개발 환경 테스트 API")
public class TestController {

    private final MemberRepository memberRepository;

    @Operation(
            summary = "Oracle DB 연결 테스트",
            description = "회원 테이블의 전체 데이터 개수를 조회하여 DB 연결을 확인한다."
        )
    @GetMapping("/db")
    public Map<String, Object> testDb() {

        long count = memberRepository.count();

        return Map.of(
            "message", "Oracle DB 연결 성공",
            "memberCount", count
        );
    }

}
