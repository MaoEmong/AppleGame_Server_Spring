package com.example.applerank.score;

import jakarta.validation.constraints.Min;

public record ScoreCreateRequest(
	@Min(0) int score
) {
}
