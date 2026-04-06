package com.example.applerank.score;

import java.util.List;

public record RankingResponse(
	List<RankingItemResponse> rankings
) {
}
