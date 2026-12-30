package com.example.board;

import java.io.IOException;

import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

// S3 버킷을 공개하지 않고 Spring이 대신 읽어서 전달
@RestController
public class ImageController {

	private final ImageStorage imageStorage;

	public ImageController(ImageStorage imageStorage) {
		this.imageStorage = imageStorage;
	}

	// ImageStorage가 만든 이름 형식만 받음. ../ 같은 경로로 다른 파일을 읽을 수 없음
	@GetMapping("/api/images/{name:[0-9a-f-]{36}\\.(?:png|jpg|gif|webp)}")
	public ResponseEntity<byte[]> findImage(@PathVariable String name) throws IOException {
		return ResponseEntity.ok()
				.contentType(MediaTypeFactory.getMediaType(name).orElseThrow())
				.header("X-Content-Type-Options", "nosniff")   // 이미지가 아닌 것으로 해석하지 않게 함
				.body(imageStorage.load(name));
	}
}
