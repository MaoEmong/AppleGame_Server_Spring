package com.example.applerank.score;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "scores")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Score {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(nullable = false, length = 45, unique = true)
	private String ip;

	@Column(nullable = false)
	private int score;

	@Column(nullable = false)
	private LocalDateTime createdAt;

	public Score(String ip, int score) {
		this.ip = ip;
		this.score = score;
	}

	public void updateIfHigher(int score) {
		if (score > this.score) {
			this.score = score;
			this.createdAt = LocalDateTime.now();
		}
	}

	@PrePersist
	void prePersist() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}
	}
}
