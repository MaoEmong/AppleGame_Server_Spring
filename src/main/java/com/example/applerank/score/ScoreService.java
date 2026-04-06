package com.example.applerank.score;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ScoreService {

	private final ScoreRepository scoreRepository;

	public ScoreService(ScoreRepository scoreRepository) {
		this.scoreRepository = scoreRepository;
	}

	@Transactional
	public ScoreResponse saveScore(String ip, int scoreValue) {
		Score score = scoreRepository.findByIp(ip)
			.map(existingScore -> {
				existingScore.updateIfHigher(scoreValue);
				return existingScore;
			})
			.orElseGet(() -> scoreRepository.save(new Score(ip, scoreValue)));

		return ScoreResponse.from(score);
	}

	public RankingResponse getRankings(int limit) {
		int safeLimit = Math.max(1, Math.min(limit, 100));
		List<RankingItemResponse> rankings = scoreRepository.findTop100ByOrderByScoreDescCreatedAtAscIdAsc()
			.stream()
			.limit(safeLimit)
			.map(score -> RankingItemResponse.of(0, score))
			.toList();

		List<RankingItemResponse> rankedItems = java.util.stream.IntStream.range(0, rankings.size())
			.mapToObj(index -> {
				RankingItemResponse item = rankings.get(index);
				return new RankingItemResponse(index + 1, item.id(), item.ip(), item.score(), item.createdAt());
			})
			.toList();

		return new RankingResponse(rankedItems);
	}
}
