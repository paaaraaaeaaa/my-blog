package com.example.board;

import java.io.IOException;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/posts")
public class PostController {

	private final PostRepository postRepository;
	private final ImageStorage imageStorage;

	public PostController(PostRepository postRepository, ImageStorage imageStorage) {
		this.postRepository = postRepository;
		this.imageStorage = imageStorage;
	}

	// 길이 제한은 db/schema.sql의 컬럼 크기와 같게 유지
	public record PostRequest(
			@NotBlank @Size(max = 100) String title,
			@NotBlank @Size(max = 2000) String content,
			@NotBlank @Size(max = 30) String author,
			MultipartFile image) {   // 선택 항목
	}

	@GetMapping
	public List<Post> findPosts() {
		return postRepository.findTop100ByOrderByIdDesc();
	}

	// 이미지 파일은 저장소(S3)에, 그 파일의 이름은 DB에 저장
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Post createPost(@Valid @ModelAttribute PostRequest request) throws IOException {
		MultipartFile image = request.image();
		String imageName = image == null || image.isEmpty() ? null : imageStorage.save(image);
		return postRepository.save(new Post(request.title(), request.content(), request.author(), imageName));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deletePost(@PathVariable Long id) throws IOException {
		Post post = postRepository.findById(id).orElse(null);
		if (post == null) {
			return;   // 이미 지워진 글
		}
		postRepository.delete(post);
		if (post.getImageName() != null) {
			imageStorage.delete(post.getImageName());
		}
	}
}
