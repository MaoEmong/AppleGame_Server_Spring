package com.example.applerank.score;

import java.time.LocalDateTime;

public record RankingItemResponse(
	int rank,
	Integer id,
	String ip,
	int score,
	LocalDateTime createdAt
) {
	public static RankingItemResponse of(int rank, Score score) {
		return new RankingItemResponse(rank, score.getId(), score.getIp(), score.getScore(), score.getCreatedAt());
	}
}
