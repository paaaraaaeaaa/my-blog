package com.example.board;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;

// 환경 변수 S3_BUCKET이 있으면 S3에, 없으면 uploads 폴더에 이미지를 저장
@Component
public class ImageStorage {

	private static final Path LOCAL_FOLDER = Path.of("uploads");

	// 여기에 없는 형식은 거절. SVG와 HTML은 안에 스크립트를 넣을 수 있어 허용하지 않음
	private static final Map<String, String> EXTENSIONS = Map.of(
			"image/png", ".png",
			"image/jpeg", ".jpg",
			"image/gif", ".gif",
			"image/webp", ".webp");

	private final String bucket;
	private final S3Client s3;   // S3를 쓰지 않으면 null

	public ImageStorage(@Value("${app.s3-bucket}") String bucket) {
		this.bucket = bucket;
		// 액세스 키를 적지 않음. EC2에 연결한 IAM 역할의 권한을 SDK가 자동으로 사용
		this.s3 = bucket.isBlank() ? null : S3Client.builder().region(Region.AP_NORTHEAST_2).build();
	}

	public String location() {
		return s3 == null ? "local" : "S3";
	}

	// 올린 사람이 정한 파일 이름은 쓰지 않고 새 이름을 만들어 반환
	public String save(MultipartFile file) throws IOException {
		String contentType = String.valueOf(file.getContentType());
		String extension = EXTENSIONS.get(contentType);
		if (extension == null) {
			throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE);
		}
		String name = UUID.randomUUID() + extension;
		if (s3 == null) {
			Files.createDirectories(LOCAL_FOLDER);
			Files.write(LOCAL_FOLDER.resolve(name), file.getBytes());
		} else {
			s3.putObject(request -> request.bucket(bucket).key(name).contentType(contentType),
					RequestBody.fromBytes(file.getBytes()));
		}
		return name;
	}

	public byte[] load(String name) throws IOException {
		try {
			return s3 == null
					? Files.readAllBytes(LOCAL_FOLDER.resolve(name))
					: s3.getObjectAsBytes(request -> request.bucket(bucket).key(name)).asByteArray();
		} catch (NoSuchFileException | NoSuchKeyException e) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND);
		}
	}

	public void delete(String name) throws IOException {
		if (s3 == null) {
			Files.deleteIfExists(LOCAL_FOLDER.resolve(name));
		} else {
			s3.deleteObject(request -> request.bucket(bucket).key(name));
		}
	}
}
