package com.example.board;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

// GitHub Actions의 MySQL은 비어 있으므로 테스트를 시작할 때 테이블을 만든다
@SpringBootTest(properties = {
		"spring.sql.init.mode=always",
		"spring.sql.init.schema-locations=file:db/schema.sql"
})
@AutoConfigureMockMvc
@Transactional   // 테스트가 끝나면 넣은 데이터를 되돌림
class BoardApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void createsListsAndDeletesPostWithImage() throws Exception {
		byte[] imageBytes = {1, 2, 3};
		String body = mockMvc.perform(multipart("/api/posts")
						.file(new MockMultipartFile("image", "../../사진.png", "image/png", imageBytes))
						.param("title", "첫 배포")
						.param("content", "한글과 이모지 🚀")
						.param("author", "학생"))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
		Integer id = JsonPath.read(body, "$.id");
		String imageUrl = "/api/images/" + JsonPath.read(body, "$.imageName");

		mockMvc.perform(get("/api/posts"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(id))
				.andExpect(jsonPath("$[0].content").value("한글과 이모지 🚀"));
		mockMvc.perform(get(imageUrl))
				.andExpect(status().isOk())
				.andExpect(content().contentType("image/png"))
				.andExpect(content().bytes(imageBytes));

		mockMvc.perform(delete("/api/posts/" + id)).andExpect(status().isNoContent());
		mockMvc.perform(get("/api/posts")).andExpect(jsonPath("$[*].id", not(hasItem(id))));
		mockMvc.perform(get(imageUrl)).andExpect(status().isNotFound());
	}

	@Test
	void createsPostWithoutImage() throws Exception {
		mockMvc.perform(multipart("/api/posts")
						.param("title", "제목").param("content", "내용").param("author", "학생"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.imageName").isEmpty());
	}

	@Test
	void rejectsBlankTitle() throws Exception {
		mockMvc.perform(multipart("/api/posts")
						.param("title", " ").param("content", "내용").param("author", "학생"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void rejectsFileThatCanContainScript() throws Exception {
		mockMvc.perform(multipart("/api/posts")
						.file(new MockMultipartFile("image", "a.svg", "image/svg+xml", new byte[] {1}))
						.param("title", "제목").param("content", "내용").param("author", "학생"))
				.andExpect(status().isUnsupportedMediaType());
	}

	// CloudFront가 붙이는 Forwarded 헤더가 ALB의 X-Forwarded-Proto보다 우선하는지 확인
	@Test
	void recognizesHttpsBehindCloudFront() throws Exception {
		mockMvc.perform(get("/api/health")
						.header("Forwarded", "proto=https")
						.header("X-Forwarded-Proto", "http")
						.header("X-Forwarded-Port", "80"))
				.andExpect(jsonPath("$.scheme").value("https"));
	}
}
