package com.example.applerank.score;

import java.time.LocalDateTime;

public record ScoreResponse(
	Integer id,
	String ip,
	int score,
	LocalDateTime createdAt
) {
	public static ScoreResponse from(Score score) {
		return new ScoreResponse(score.getId(), score.getIp(), score.getScore(), score.getCreatedAt());
	}
}
