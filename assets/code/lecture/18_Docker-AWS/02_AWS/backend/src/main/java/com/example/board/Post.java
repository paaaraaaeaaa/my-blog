package com.example.board;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "posts")
public class Post {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String title;
	private String content;
	private String author;
	private String imageName;   // 이미지가 없으면 null
	private Instant createdAt;

	protected Post() {   // JPA가 사용
	}

	public Post(String title, String content, String author, String imageName) {
		this.title = title;
		this.content = content;
		this.author = author;
		this.imageName = imageName;
		this.createdAt = Instant.now();
	}

	public Long getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public String getContent() {
		return content;
	}

	public String getAuthor() {
		return author;
	}

	public String getImageName() {
		return imageName;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
