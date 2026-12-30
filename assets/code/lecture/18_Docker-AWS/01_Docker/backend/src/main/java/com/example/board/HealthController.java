package com.example.board;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// ALB의 상태 검사 주소. 화면 위쪽의 "실행 환경" 표시에도 사용
@RestController
public class HealthController {

	private final String env;
	private final ImageStorage imageStorage;

	public HealthController(@Value("${app.env}") String env, ImageStorage imageStorage) {
		this.env = env;
		this.imageStorage = imageStorage;
	}

	// 공개되는 주소이므로 비밀번호나 DB 주소는 응답에 넣지 않는다
	public record HealthResponse(String status, String env, String scheme, String storage) {
	}

	@GetMapping("/api/health")
	public HealthResponse health(HttpServletRequest request) {
		return new HealthResponse("ok", env, request.getScheme(), imageStorage.location());
	}
}
