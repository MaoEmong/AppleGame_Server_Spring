package com.example.applerank.score;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ScoreRepository extends JpaRepository<Score, Integer> {

	Optional<Score> findByIp(String ip);

	List<Score> findTop100ByOrderByScoreDescCreatedAtAscIdAsc();
}
